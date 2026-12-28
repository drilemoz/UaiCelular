package br.dev.alsistemas.core

import java.net.URI
import java.time.Instant

object CorePolicy {
    const val DAY = 86_400_000L
    const val MAX_BYTES = 256 * 1024
    fun safeHttps(value: String): Boolean = runCatching {
        val uri = URI(value)
        value.length <= 2048 && uri.scheme == "https" && !uri.host.isNullOrBlank() &&
            uri.userInfo == null && uri.port in listOf(-1, 443) && !value.any { it.isWhitespace() || it == '\\' }
    }.getOrDefault(false)
    fun due(last: Long, now: Long, interval: Long = DAY): Boolean = last <= 0 || now < last || now - last >= interval
    fun validDate(value: String): Instant? = runCatching { Instant.parse(value) }.getOrNull()
    fun inWindow(published: String, expires: String, now: Instant): Boolean {
        val start = validDate(published) ?: return false
        val end = validDate(expires) ?: return false
        return start < end && now >= start && now < end
    }
    /** Only a locally configured static, amount-free Pix BR Code for the trusted key. */
    fun validPixPayload(payload: String, key: String): Boolean = runCatching {
        require(payload.length in 40..512 && payload.all { it.code in 32..126 })
        fun parse(text: String): Map<String, String> {
            val map = linkedMapOf<String, String>(); var pos = 0
            while (pos < text.length) {
                require(pos + 4 <= text.length)
                val id = text.substring(pos, pos + 2); require(id.all(Char::isDigit))
                val len = text.substring(pos + 2, pos + 4).toInt(); pos += 4
                require(len > 0 && pos + len <= text.length && id !in map)
                map[id] = text.substring(pos, pos + len); pos += len
            }
            return map
        }
        val fields = parse(payload)
        require(fields.keys.first() == "00" && fields.keys.last() == "63" && fields["00"] == "01")
        require(fields["01"] == null || fields["01"] == "11")
        require(fields["53"] == "986" && fields["58"] == "BR" && fields["54"] == null)
        require(fields["52"]?.matches(Regex("[0-9]{4}")) == true && !fields["59"].isNullOrBlank() && !fields["60"].isNullOrBlank())
        val accounts = fields.filterKeys { it.toInt() in 26..51 }
        require(accounts.size == 1)
        val account = parse(accounts.values.single())
        require(account["00"]?.lowercase() == "br.gov.bcb.pix" && account["01"] == key && account["25"] == null)
        require(parse(fields["62"] ?: error("missing txid"))["05"]?.isNotBlank() == true)
        val expected = fields["63"] ?: error("missing CRC")
        require(expected.matches(Regex("[0-9A-Fa-f]{4}")))
        var crc = 0xffff
        for (b in payload.dropLast(4).toByteArray(Charsets.US_ASCII)) {
            crc = crc xor ((b.toInt() and 255) shl 8)
            repeat(8) { crc = ((crc shl 1) xor (if (crc and 0x8000 != 0) 0x1021 else 0)) and 0xffff }
        }
        require(expected.toInt(16) == crc)
        true
    }.getOrDefault(false)
    enum class Notice { NONE, WELCOME, UPDATE }
    fun notice(welcomed: Boolean, previous: String, seen: String, current: String, welcomeEnabled: Boolean): Notice = when {
        seen == current -> Notice.NONE
        previous.isNotBlank() && previous != current -> Notice.UPDATE
        !welcomed && previous.isBlank() && welcomeEnabled -> Notice.WELCOME
        else -> Notice.NONE
    }
}
