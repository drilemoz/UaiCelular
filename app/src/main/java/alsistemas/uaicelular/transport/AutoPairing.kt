package alsistemas.uaicelular.transport

import alsistemas.uaicelular.security.CryptoBox
import org.json.JSONObject
import java.net.Inet4Address
import java.net.InetSocketAddress
import java.net.NetworkInterface
import java.net.Socket
import java.security.KeyFactory
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.MessageDigest
import java.security.spec.ECGenParameterSpec
import java.security.spec.X509EncodedKeySpec
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import javax.crypto.KeyAgreement

/** Busca na rede local e pareamento com aceite no monitorado.
 * ECDH efêmero com compromisso prévio: os dois aparelhos mostram o mesmo código de 6 dígitos,
 * e a chave permanente só é enviada, cifrada, depois do aceite local. */
object AutoPairing {
    const val DECISION_SECONDS = 60L
    private const val COOLDOWN_MS = 30_000L

    data class Found(val host: String, val name: String)

    class Request(val address: String, val name: String, val code: String) {
        private val latch = CountDownLatch(1)
        @Volatile var accepted = false
            private set
        fun decide(accept: Boolean) { if (latch.count > 0) { accepted = accept; latch.countDown() } }
        val open: Boolean get() = latch.count > 0
        internal fun await(): Boolean {
            if (!latch.await(DECISION_SECONDS, TimeUnit.SECONDS)) decide(false)
            return accepted
        }
    }

    @Volatile var pending: Request? = null
        private set
    @Volatile var listener: (() -> Unit)? = null
    @Volatile var onRequest: ((Request) -> Unit)? = null
    private var busy = false
    private var blockedUntil = 0L

    private fun sha(vararg parts: ByteArray): ByteArray =
        MessageDigest.getInstance("SHA-256").apply { parts.forEach { update(it) } }.digest()
    private fun keyPair(): KeyPair = KeyPairGenerator.getInstance("EC")
        .apply { initialize(ECGenParameterSpec("secp256r1")) }.generateKeyPair()
    private fun bytes(value: String): ByteArray = java.util.Base64.getUrlDecoder().decode(value)
    private fun sessionKey(own: KeyPair, other: ByteArray, transcript: ByteArray): ByteArray {
        val public = KeyFactory.getInstance("EC").generatePublic(X509EncodedKeySpec(other))
        val shared = KeyAgreement.getInstance("ECDH").run { init(own.private); doPhase(public, true); generateSecret() }
        return sha("uai-auto-key".toByteArray(), shared, transcript)
    }
    private fun code(transcript: ByteArray): String {
        val d = sha("uai-auto-code".toByteArray(), transcript)
        val n = (0 until 4).fold(0L) { acc, i -> (acc shl 8) or (d[i].toLong() and 0xff) }
        return (n % 1_000_000L).toString().padStart(6, '0')
    }
    private fun line(json: JSONObject) = (json.toString() + "\n").toByteArray(Charsets.UTF_8)
    private fun read(socket: Socket) =
        JSONObject(String(WireProtocol.receive(socket.getInputStream(), 4 * 1024), Charsets.UTF_8))

    /** Lado monitorado. [hello] já foi lido pelo servidor. */
    fun serve(socket: Socket, hello: JSONObject, deviceName: String, permanentKey: () -> ByteArray?) {
        val out = socket.getOutputStream()
        fun answer(type: String) = JSONObject().put("auto", type).put("name", deviceName)
            .put("appVersion", AppVersion.WIRE_COMPAT)
        if (hello.optString("auto") == "discover") { WireProtocol.send(out, line(answer("here"))); return }
        if (hello.optString("auto") != "hello" || !AppVersion.compatible(hello.optString("appVersion"))) return
        synchronized(this) {
            if (busy || System.currentTimeMillis() < blockedUntil) return
            busy = true
        }
        try {
            val own = keyPair()
            val nonce = CryptoBox.newPairingKey()
            WireProtocol.send(out, line(answer("offer").put("pub", CryptoBox.encode(own.public.encoded))
                .put("nonce", CryptoBox.encode(nonce))))
            val reveal = read(socket)
            val otherPub = bytes(reveal.getString("pub"))
            val otherNonce = bytes(reveal.getString("nonce"))
            if (!MessageDigest.isEqual(sha(otherPub, otherNonce), bytes(hello.getString("commit")))) return
            val transcript = sha(otherPub, own.public.encoded, otherNonce, nonce)
            val secret = sessionKey(own, otherPub, transcript)
            val request = Request(socket.inetAddress?.hostAddress.orEmpty(),
                hello.optString("name").filter { it >= ' ' }.take(48).ifBlank { "Aparelho não identificado" },
                code(transcript))
            pending = request
            onRequest?.invoke(request)
            listener?.invoke()
            val accepted = request.await()
            val key = if (accepted) permanentKey() else null
            val result = JSONObject().put("op", if (key != null) "pairOk" else "denied")
            if (key != null) result.put("key", CryptoBox.encode(key))
            else synchronized(this) { blockedUntil = System.currentTimeMillis() + COOLDOWN_MS }
            WireProtocol.send(out, WireProtocol.encode(secret, result))
        } finally {
            pending?.decide(false)
            pending = null
            synchronized(this) { busy = false }
            listener?.invoke()
        }
    }

    fun cancel() { pending?.decide(false) }

    /** Lado controlador: procura na sub-rede /24 de cada IPv4 privado. Fora da thread principal. */
    fun scan(): List<Found> {
        val own = NetworkInterface.getNetworkInterfaces().toList().filter { it.isUp && !it.isLoopback }
            .flatMap { it.inetAddresses.toList().filterIsInstance<Inet4Address>() }
            .mapNotNull { it.hostAddress }.filter { PairingCode.isPrivateIpv4(it) }
        val targets = own.flatMap { ip -> (1..254).map { ip.substringBeforeLast('.') + "." + it } }
            .distinct().filter { it !in own }.take(1016)
        val pool = Executors.newFixedThreadPool(48)
        return try {
            pool.invokeAll(targets.map { host -> java.util.concurrent.Callable { probe(host) } })
                .mapNotNull { runCatching { it.get() }.getOrNull() }
        } finally { pool.shutdownNow() }
    }

    private fun probe(host: String): Found? = runCatching {
        Socket().use { socket ->
            socket.connect(InetSocketAddress(host, WireProtocol.PORT), 700)
            socket.soTimeout = 1500
            WireProtocol.send(socket.getOutputStream(), line(JSONObject().put("auto", "discover")))
            val reply = read(socket)
            if (reply.optString("auto") != "here") null
            else Found(host, reply.optString("name").take(48).ifBlank { host })
        }
    }.getOrNull()

    /** Lado controlador: [showCode] é chamado quando o monitorado está aguardando o aceite. */
    fun request(host: String, deviceName: String, showCode: (String) -> Unit): ByteArray {
        require(PairingCode.isPrivateIpv4(host))
        return Socket().use { socket ->
            socket.connect(InetSocketAddress(host, WireProtocol.PORT), 4500)
            socket.soTimeout = 6500
            val own = keyPair()
            val nonce = CryptoBox.newPairingKey()
            WireProtocol.send(socket.getOutputStream(), line(JSONObject().put("auto", "hello")
                .put("commit", CryptoBox.encode(sha(own.public.encoded, nonce)))
                .put("name", deviceName).put("appVersion", AppVersion.WIRE_COMPAT)))
            val offer = read(socket)
            check(AppVersion.compatible(offer.optString("appVersion"))) {
                AppVersion.incompatibility(offer.optString("appVersion"))
            }
            val otherPub = bytes(offer.getString("pub"))
            val transcript = sha(own.public.encoded, otherPub, nonce, bytes(offer.getString("nonce")))
            val secret = sessionKey(own, otherPub, transcript)
            WireProtocol.send(socket.getOutputStream(), line(JSONObject()
                .put("pub", CryptoBox.encode(own.public.encoded)).put("nonce", CryptoBox.encode(nonce))))
            showCode(code(transcript))
            socket.soTimeout = ((DECISION_SECONDS + 8) * 1000).toInt()
            val result = WireProtocol.decode(secret, WireProtocol.receive(socket.getInputStream(), 4 * 1024))
            check(result.optString("op") == "pairOk") { "O pedido foi recusado ou expirou no outro aparelho." }
            CryptoBox.decodeKey(result.getString("key"))
        }
    }
}
