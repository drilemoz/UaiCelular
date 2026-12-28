package alsistemas.uaicelular.diagnostics

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import java.util.concurrent.Executors

/** Exportação local do registro sanitizado. Nunca executada no handler fatal. */
internal object CrashExport {
    private val worker = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())
    private const val PREFS = "local_crash_exports"
    private const val KEY = "last_exported_id"
    private val path = "${Environment.DIRECTORY_DOWNLOADS}/Uai Celular/"

    fun auto(context: Context, snapshot: CrashJournal.Snapshot, onResult: (String) -> Unit) {
        val app = context.applicationContext
        worker.execute {
            val result = if (Build.VERSION.SDK_INT < 29) {
                "Android 8/9: use Salvar TXT para escolher Downloads."
            } else runCatching {
                val prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                if (prefs.getString(KEY, null) != snapshot.id) {
                    saveDownloads(app, snapshot)
                    prefs.edit().putString(KEY, snapshot.id).commit()
                }
                "TXT exportado em Downloads/Uai Celular."
            }.getOrElse { "Não foi possível exportar automaticamente. Use Salvar TXT." }
            main.post { onResult(result) }
        }
    }

    @android.annotation.TargetApi(29)
    private fun saveDownloads(context: Context, snapshot: CrashJournal.Snapshot) {
        val resolver = context.contentResolver
        val collection = MediaStore.Downloads.EXTERNAL_CONTENT_URI
        val name = CrashReportPolicy.exportName(snapshot.id)
        // Evita duplicar se o processo caiu entre publicar o arquivo e salvar a preferência.
        val exists = resolver.query(collection, arrayOf(MediaStore.MediaColumns._ID),
            "${MediaStore.MediaColumns.DISPLAY_NAME} = ? AND ${MediaStore.MediaColumns.RELATIVE_PATH} = ? AND ${MediaStore.MediaColumns.IS_PENDING} = 0",
            arrayOf(name, path), null)?.use { it.moveToFirst() } == true
        if (exists) return
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, name)
            put(MediaStore.MediaColumns.MIME_TYPE, "text/plain")
            put(MediaStore.MediaColumns.RELATIVE_PATH, path)
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }
        val uri = resolver.insert(collection, values) ?: error("Downloads indisponível")
        try {
            resolver.openOutputStream(uri, "w")?.use { it.write(snapshot.text.toByteArray(Charsets.UTF_8)) }
                ?: error("Arquivo indisponível")
            val published = resolver.update(uri, ContentValues().apply {
                put(MediaStore.MediaColumns.IS_PENDING, 0)
            }, null, null)
            check(published > 0)
        } catch (failure: Throwable) {
            runCatching { resolver.delete(uri, null, null) }
            throw failure
        }
    }

    fun saveDocument(context: Context, uri: Uri, text: String, onResult: (Boolean) -> Unit) {
        val app = context.applicationContext
        worker.execute {
            val ok = runCatching {
                app.contentResolver.openOutputStream(uri, "wt")?.use { it.write(text.toByteArray(Charsets.UTF_8)) }
                    ?: error("Documento indisponível")
            }.isSuccess
            main.post { onResult(ok) }
        }
    }
}
