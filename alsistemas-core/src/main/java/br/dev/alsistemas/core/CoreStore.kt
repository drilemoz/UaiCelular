package br.dev.alsistemas.core

import android.content.Context
import org.json.JSONObject
import org.json.JSONArray
import java.net.URL
import javax.net.ssl.HttpsURLConnection
import java.time.Instant
import java.util.concurrent.atomic.AtomicBoolean

/** Independent of the host's monitoring, accounts, update installer and private data. */
class CoreStore(context: Context) {
    private val app = context.applicationContext
    private val prefs = app.getSharedPreferences("al_sistemas_core_v1", Context.MODE_PRIVATE)
    private val local = app.assets.open("al_core.json").bufferedReader().use { JSONObject(it.readText()) }
    val appId: String get() = local.getJSONObject("appConfig").getString("id")
    val endpoint: String get() = local.getJSONObject("appConfig").optString("endpoint").takeIf(CorePolicy::safeHttps).orEmpty()
    val organization get() = local.getJSONObject("organization")
    val developer get() = local.getJSONObject("developer")
    val contacts get() = local.getJSONObject("contacts")
    // Until a signed payment contract exists, remote payment/identity/contact fields are NEVER consumed.
    val donations get() = local.getJSONObject("donations")
    val pixKey get() = donations.getString("pixKey")
    val pixPayload get() = donations.optString("pixPayload").takeIf { CorePolicy.validPixPayload(it, pixKey) }
    val portal get() = organization.getString("site")
    private fun items(root: JSONObject, key: String): List<JSONObject> {
        val a = root.optJSONArray(key) ?: return emptyList()
        return (0 until a.length()).mapNotNull { a.optJSONObject(it) }
    }
    private fun validate(root: JSONObject): Boolean = runCatching {
        require(root.opt("schemaVersion") is Number && root.optInt("schemaVersion", -1) == 1 && root.opt("configVersion") is Number && root.optLong("configVersion", -1) >= 1)
        require(CorePolicy.validDate(root.optString("updatedAt")) != null)
        val config = root.getJSONObject("appConfig")
        require(config.getString("id") == appId)
        for (key in listOf("welcomeEnabled", "announcementsEnabled", "donationsEnabled"))
            require(!config.has(key) || config.opt(key) is Boolean)
        require(config.optString("welcomeMessage").length <= 600)
        for (key in listOf("organization", "developer", "contacts", "donations", "preferences")) require(root.optJSONObject(key) != null)
        for (key in listOf("supporters", "applications", "announcements")) {
            val a = root.getJSONArray(key)
            require(a.length() <= 200)
            val ids = mutableSetOf<String>()
            for (i in 0 until a.length()) {
                val item = a.getJSONObject(i)
                val id = item.getString("id")
                require(id.matches(Regex("[A-Za-z0-9._-]{1,100}")) && ids.add(id))
                for (field in listOf("url", "downloadUrl", "iconUrl")) {
                    val value = item.optString(field)
                    require(value.isBlank() || CorePolicy.safeHttps(value))
                }
                when (key) {
                    "supporters" -> { require(item.optBoolean("anonymous") || item.optBoolean("nameAuthorized")); require(item.optString("name").length <= 100) }
                    "applications" -> { require(item.getString("name").length in 1..100); require(item.optString("description").length <= 1000) }
                    "announcements" -> {
                        require(item.getString("title").length in 1..160 && item.getString("message").length in 1..4000)
                        val start = CorePolicy.validDate(item.getString("publishedAt")) ?: error("date")
                        val end = CorePolicy.validDate(item.getString("expiresAt")) ?: error("date")
                        require(start < end)
                        require(item.optString("frequency", "once") in listOf("once", "daily", "manual"))
                        if (item.has("appIds")) {
                            val targets = item.getJSONArray("appIds")
                            require(targets.length() <= 200 && (0 until targets.length()).all { targets.opt(it) is String && targets.getString(it).matches(Regex("[A-Za-z0-9._-]{1,100}")) })
                        }
                        require(item.optInt("minVersionCode", 0) >= 0 && item.optInt("maxVersionCode", Int.MAX_VALUE) >= item.optInt("minVersionCode", 0))
                    }
                }
            }
        }
        true
    }.getOrDefault(false)
    private fun cached(): JSONObject? = runCatching { JSONObject(prefs.getString("cache", "") ?: "") }
        .getOrNull()?.takeIf(::validate)
    private fun config() = cached() ?: local
    fun flag(key: String) = config().getJSONObject("appConfig").optBoolean(key, local.getJSONObject("appConfig").optBoolean(key, true))
    fun welcomeMessage(): String = config().getJSONObject("appConfig").optString("welcomeMessage").take(600)
    fun supporters() = items(config(), "supporters").filter { it.optBoolean("anonymous") || it.optBoolean("nameAuthorized") }
        .filter { it.optString("projectId").let { id -> id.isBlank() || id == appId } }
    fun applications() = items(config(), "applications").filter { it.optString("id") != appId }
    fun announcements(versionCode: Int, now: Instant = Instant.now()): List<JSONObject> = if (!flag("announcementsEnabled")) emptyList() else
        items(config(), "announcements").filter { item ->
            val targets = item.optJSONArray("appIds") ?: JSONArray()
            (targets.length() == 0 || (0 until targets.length()).any { targets.optString(it) == appId }) &&
                versionCode in item.optInt("minVersionCode", 0)..item.optInt("maxVersionCode", Int.MAX_VALUE) &&
                CorePolicy.inWindow(item.optString("publishedAt"), item.optString("expiresAt"), now) && !prefs.getBoolean("dismiss_${item.optString("id")}", false)
        }.sortedByDescending { it.optInt("priority", 0) }
    fun unread(item: JSONObject): Boolean = prefs.getLong("read_${item.getString("id")}", 0) == 0L
    fun read(item: JSONObject) { prefs.edit().putLong("read_${item.getString("id")}", System.currentTimeMillis()).apply() }
    fun dismiss(item: JSONObject) { prefs.edit().putBoolean("dismiss_${item.getString("id")}", true).apply() }
    fun eligible(item: JSONObject): Boolean {
        if (optionalDisabled) return false
        val last = prefs.getLong("read_${item.getString("id")}", 0)
        return when (item.optString("frequency", "once")) { "once" -> last == 0L; "daily" -> CorePolicy.due(last, System.currentTimeMillis()); else -> false }
    }
    var optionalDisabled: Boolean
        get() = prefs.getBoolean("optional_disabled", false)
        set(value) { prefs.edit().putBoolean("optional_disabled", value).apply() }
    fun previousVersion(legacy: String, installed: String): String {
        val previous = prefs.getString("installed", "").orEmpty()
        if (previous != installed) {
            prefs.edit().putString("previous", previous.ifBlank { legacy }).putString("installed", installed).apply()
        }
        return prefs.getString("previous", "").orEmpty()
    }
    fun notice(previous: String, installed: String): CorePolicy.Notice = CorePolicy.notice(
        prefs.getBoolean("welcomed", false), previous, prefs.getString("seen", "").orEmpty(), installed, flag("welcomeEnabled"))
    fun acknowledge(installed: String) { prefs.edit().putBoolean("welcomed", true).putString("seen", installed).apply() }
    fun status(): String = if (endpoint.isBlank()) "Configuração local · API ainda não configurada" else prefs.getString("status", "Aguardando sincronização").orEmpty()
    fun refresh(force: Boolean = false): String {
        if (endpoint.isBlank()) return status()
        val now = System.currentTimeMillis()
        if (!CorePolicy.due(prefs.getLong("attempt", 0), now, if (force) 60_000 else CorePolicy.DAY)) return status()
        if (!busy.compareAndSet(false, true)) return "Sincronização em andamento"
        try {
            prefs.edit().putLong("attempt", now).apply()
            val deadline = android.os.SystemClock.elapsedRealtime() + 25_000L
            val connection = URL(endpoint).openConnection() as HttpsURLConnection
            try {
                connection.instanceFollowRedirects = false
                connection.connectTimeout = 8000; connection.readTimeout = 8000
                connection.setRequestProperty("Accept", "application/json")
                require(connection.responseCode == 200)
                require(connection.contentLengthLong <= CorePolicy.MAX_BYTES)
                val bytes = connection.inputStream.use { input ->
                    val out = java.io.ByteArrayOutputStream(); val buffer = ByteArray(4096)
                    while (true) { require(android.os.SystemClock.elapsedRealtime() < deadline); val n = input.read(buffer); if (n < 0) break; require(out.size() + n <= CorePolicy.MAX_BYTES); out.write(buffer, 0, n) }
                    out.toByteArray()
                }
                val text = bytes.toString(Charsets.UTF_8); val root = JSONObject(text)
                require(validate(root)); require(root.getLong("configVersion") >= (cached() ?: local).getLong("configVersion"))
                // Never persist remotely supplied payment or contact data as authoritative.
                for (key in listOf("organization", "developer", "contacts", "donations")) root.put(key, local.getJSONObject(key))
                prefs.edit().putString("cache", root.toString()).putString("status", "Informações sincronizadas").apply()
            } finally { connection.disconnect() }
        } catch (_: Exception) { prefs.edit().putString("status", "Não foi possível sincronizar. Informações disponíveis mantidas.").apply() }
        finally { busy.set(false) }
        return status()
    }
    companion object { private val busy = AtomicBoolean(false) }
}
