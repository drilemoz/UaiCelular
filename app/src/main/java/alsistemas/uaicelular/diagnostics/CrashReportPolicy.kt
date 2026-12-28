package alsistemas.uaicelular.diagnostics

/** Apenas metadados técnicos: nunca serializa mensagens, argumentos ou valores de variáveis. */
internal object CrashReportPolicy {
    const val MAX_REPORTS = 8
    const val MAX_CAUSES = 5
    const val MAX_FRAMES = 24
    const val MAX_FILE_BYTES = 64 * 1024

    fun needsRecovery(currentVersion: String, reportVersion: String?, reportId: String?, acknowledgedId: String?): Boolean =
        reportVersion == currentVersion && !reportId.isNullOrBlank() && reportId != acknowledgedId

    fun shouldShowNotice(reportId: String?, dismissedId: String?): Boolean =
        !reportId.isNullOrBlank() && reportId != dismissedId

    fun exportName(reportId: String): String {
        require(Regex("[0-9]{1,19}-[0-9a-f-]{36}\\.txt").matches(reportId))
        return "Uai-Celular-erro-$reportId"
    }

    private fun symbol(value: String): String = value.take(160).map {
        if (it.isLetterOrDigit() || it in ".$ _<>-" && it != ' ') it else '_'
    }.joinToString("")

    fun describe(error: Throwable): String = buildString {
        val seen = java.util.Collections.newSetFromMap(java.util.IdentityHashMap<Throwable, Boolean>())
        var cause: Throwable? = error
        repeat(MAX_CAUSES) {
            val current = cause ?: return@buildString
            if (!seen.add(current)) return@buildString
            if (it > 0) appendLine("Causa:")
            appendLine(symbol(current.javaClass.name))
            current.stackTrace.take(MAX_FRAMES).forEach { frame ->
                appendLine("  ${symbol(frame.className)}.${symbol(frame.methodName)}:${frame.lineNumber}")
            }
            cause = current.cause
        }
    }.take(MAX_FILE_BYTES / 4)
}
