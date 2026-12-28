package alsistemas.uaicelular.diagnostics

import android.app.ActivityManager
import android.app.ApplicationExitInfo
import android.content.Context
import android.os.Build
import android.os.Looper
import android.util.AtomicFile
import alsistemas.uaicelular.BuildConfig
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean

/** Registro privado, limitado e independente de Compose, rede e preferências do aplicativo. */
internal object CrashJournal {
    enum class Stage(val label: String) {
        APPLICATION("Processo inicializado"), CREATE("Criação da tela principal"),
        RESUME("Retomada da tela principal"), NEWS("Abertura das novidades"), RUNNING("Interface em execução")
    }
    @Volatile var stage = Stage.APPLICATION
    private val installed = AtomicBoolean(false)
    private val recording = AtomicBoolean(false)
    private val skipAutomaticNews = AtomicBoolean(false)
    private const val PREFS = "local_crash_diagnostics"
    private const val ACK = "acknowledged_report"
    private val reportName = Regex("[0-9]{1,19}-[0-9a-f-]{36}\\.txt")

    private fun directory(context: Context) = File(context.filesDir, "crash_diagnostics")
    private fun reports(context: Context): List<File> = directory(context).listFiles()
        .orEmpty().filter { it.isFile && reportName.matches(it.name) }
        .sortedWith(compareByDescending<File> { it.name.substringBefore('-').toLongOrNull() ?: 0L }
            .thenByDescending { it.name })
    private fun read(file: File): String? = runCatching {
        if (file.length() !in 1L..CrashReportPolicy.MAX_FILE_BYTES.toLong()) null
        else AtomicFile(file).readFully().toString(Charsets.UTF_8)
    }.getOrNull()
    private fun date(ms: Long) = SimpleDateFormat("dd/MM/yyyy HH:mm:ss Z", Locale.ROOT).format(Date(ms))

    fun install(context: Context) {
        if (!installed.compareAndSet(false, true)) return
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            try {
                if (recording.compareAndSet(false, true)) runCatching { record(context, thread, error) }
            } finally {
                // O Android continua tratando a falha fatal; não mantém uma thread corrompida viva.
                try { previous?.uncaughtException(thread, error) } finally {
                    android.os.Process.killProcess(android.os.Process.myPid())
                    kotlin.system.exitProcess(10)
                }
            }
        }
    }

    private fun record(context: Context, thread: Thread, error: Throwable) {
        val now = System.currentTimeMillis()
        val dir = directory(context)
        if (!dir.isDirectory && !dir.mkdirs()) return
        val file = AtomicFile(File(dir, "$now-${UUID.randomUUID()}.txt"))
        val text = buildString {
            appendLine("Versão: ${BuildConfig.VERSION_NAME}")
            appendLine("Data: ${date(now)}")
            appendLine("Android: ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})")
            appendLine("Thread: ${if (thread == Looper.getMainLooper().thread) "principal" else "secundária"}")
            appendLine("Última etapa da interface: ${stage.label}")
            appendLine("Exceção (sem mensagens ou dados de entrada):")
            append(CrashReportPolicy.describe(error))
        }
        val stream = file.startWrite()
        try {
            stream.write(text.toByteArray(Charsets.UTF_8))
            file.finishWrite(stream)
        } catch (failure: Throwable) {
            file.failWrite(stream)
            throw failure
        }
        reports(context).drop(CrashReportPolicy.MAX_REPORTS).forEach { AtomicFile(it).delete() }
    }

    data class Snapshot(val id: String, val text: String)

    fun latestSnapshot(context: Context): Snapshot? = runCatching {
        reports(context).firstNotNullOfOrNull { file -> read(file)?.let { Snapshot(file.name, it) } }
    }.getOrNull()

    fun pendingNotice(context: Context): Snapshot? = runCatching {
        val latest = latestSnapshot(context) ?: return null
        val dismissed = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("dismissed_notice", null)
        latest.takeIf { CrashReportPolicy.shouldShowNotice(it.id, dismissed) }
    }.getOrNull()

    fun dismissNotice(context: Context, id: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString("dismissed_notice", id).apply()
    }

    fun needsRecovery(context: Context): Boolean = runCatching {
        val latest = reports(context).firstOrNull() ?: return false
        val version = read(latest)?.lineSequence()?.firstOrNull()?.removePrefix("Versão: ")
        val acknowledged = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(ACK, null)
        CrashReportPolicy.needsRecovery(BuildConfig.VERSION_NAME, version, latest.name, acknowledged)
    }.getOrDefault(false)

    /** Reconhecer uma falha não apaga o relatório nem os dados do aplicativo. */
    fun acknowledge(context: Context): Boolean = runCatching {
        val latest = reports(context).firstOrNull() ?: return true
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(ACK, latest.name).commit()
    }.getOrDefault(false)

    /** Apenas uma tentativa no mesmo processo; não marca novidades como lidas. */
    fun prepareManualRetry() { skipAutomaticNews.set(true) }
    fun consumeSkipAutomaticNews(): Boolean = skipAutomaticNews.getAndSet(false)

    fun clearLocal(context: Context) {
        reports(context).forEach { AtomicFile(it).delete() }
    }

    fun report(context: Context): String = buildString {
        appendLine("Uai Celular ${BuildConfig.VERSION_NAME} · SDK ${Build.VERSION.SDK_INT}")
        appendLine("Aparelho: ${Build.MANUFACTURER} ${Build.MODEL}")
        appendLine("\nFALHAS REGISTRADAS PELO APLICATIVO")
        val local = runCatching { reports(context).take(CrashReportPolicy.MAX_REPORTS).mapNotNull(::read) }.getOrDefault(emptyList())
        if (local.isEmpty()) appendLine("Nenhuma falha registrada desde a instalação do diagnóstico.")
        local.forEach { appendLine(); appendLine(it) }
        appendLine("\nENCERRAMENTOS INFORMADOS PELO ANDROID")
        appendLine(systemHistory(context))
        appendLine("\nRegistro local. Sem mensagens de exceção, SMS, IP, chaves ou dados de pareamento.")
    }

    private fun systemHistory(context: Context): String {
        if (Build.VERSION.SDK_INT < 30) return "Histórico do sistema disponível a partir do Android 11."
        return runCatching {
            val manager = context.getSystemService(ActivityManager::class.java)
                ?: return "Histórico indisponível."
            manager.getHistoricalProcessExitReasons(context.packageName, 0, 16).mapNotNull { exit ->
                val reason = when (exit.reason) {
                    ApplicationExitInfo.REASON_CRASH -> "Falha Java/Kotlin"
                    ApplicationExitInfo.REASON_CRASH_NATIVE -> "Falha nativa"
                    ApplicationExitInfo.REASON_ANR -> "Aplicativo não respondeu (ANR)"
                    ApplicationExitInfo.REASON_INITIALIZATION_FAILURE -> "Falha na inicialização"
                    ApplicationExitInfo.REASON_LOW_MEMORY -> "Encerrado por falta de memória"
                    else -> null
                }
                reason?.let { "${date(exit.timestamp)} — $it (versão não informada pelo Android)" }
            }.take(10).joinToString("\n").ifBlank { "Nenhum encerramento anormal disponível." }
        }.getOrDefault("O Android não disponibilizou o histórico.")
    }
}
