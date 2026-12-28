package alsistemas.uaicelular.updates

internal object UpdateNoticePolicy {
    const val FOREGROUND_INTERVAL_MS = 120_000L
    fun allowAutomaticDownload(code: Long, cancelled: Long) = code > 0 && code != cancelled
    fun visibleVersion(installed: Long, available: Long, downloading: Long): Long? {
        val code = if (downloading > installed) downloading else available
        return code.takeIf { it > installed }
    }
}
