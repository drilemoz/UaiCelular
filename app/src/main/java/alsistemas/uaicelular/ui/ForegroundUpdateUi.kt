package alsistemas.uaicelular.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import alsistemas.uaicelular.BuildConfig
import alsistemas.uaicelular.updates.UpdateController
import alsistemas.uaicelular.updates.UpdateNoticePolicy
import alsistemas.uaicelular.updates.UpdatePreferences
import kotlin.concurrent.thread

internal data class UpdateBannerSnapshot(val version: String, val detail: String, val ready: Boolean, val progress: Int?)

/** Ciclo de vida da Activity; não recria o conteúdo das abas ao mudar o progresso. */
internal class ForegroundUpdateSession(private val activity: MainActivity) {
    val state = androidx.compose.runtime.mutableStateOf<UpdateBannerSnapshot?>(null)
    private var busy = false
    private var generation = 0
    private val handler = activity.handler
    private val bannerPoller = object : Runnable {
        override fun run() {
            if (!activity.active || activity.isFinishing || activity.isDestroyed) return
            refresh()
            handler.postDelayed(this, 2_000L)
        }
    }
    private val checkPoller = object : Runnable {
        override fun run() {
            if (!activity.active || activity.isFinishing || activity.isDestroyed) return
            UpdateController.checkOnForeground(activity)
            handler.postDelayed(this, UpdateNoticePolicy.FOREGROUND_INTERVAL_MS)
        }
    }
    fun start() {
        stop()
        handler.post(bannerPoller)
        handler.postDelayed(checkPoller, UpdateNoticePolicy.FOREGROUND_INTERVAL_MS)
    }
    fun stop() {
        generation++
        handler.removeCallbacks(bannerPoller)
        handler.removeCallbacks(checkPoller)
    }
    private fun refresh() {
        if (busy) return
        val app = activity.applicationContext
        // Não criar worker periódico quando não existe versão/transferência conhecida.
        val available = UpdatePreferences.getString(app, "available_code").toLongOrNull() ?: 0L
        val downloading = UpdatePreferences.getLong(app, "download_code")
        if (maxOf(available, downloading) <= BuildConfig.VERSION_CODE.toLong()) {
            state.value = null
            return
        }
        busy = true
        val ticket = generation
        thread(name = "UaiCelular-update-banner") {
            val result = runCatching {
                val ready = UpdateController.prepared(app)
                val currentAvailable = UpdatePreferences.getString(app, "available_code").toLongOrNull() ?: 0L
                val currentDownload = UpdatePreferences.getLong(app, "download_code")
                val code = UpdateNoticePolicy.visibleVersion(BuildConfig.VERSION_CODE.toLong(), currentAvailable, currentDownload)
                    ?: return@runCatching null
                val version = if (code == currentDownload) UpdatePreferences.getString(app, "download_version")
                    else UpdateController.availableVersion(app)
                val progress = UpdateController.downloadProgress(app)
                if (!ready && progress == "Download concluído; verificando assinatura…")
                    UpdateController.reconcilePending(app)
                UpdateBannerSnapshot(version, if (ready) "Pronta para instalar" else progress ?: UpdateController.state(app),
                    ready, progress?.let { Regex("([0-9]{1,3})%").find(it)?.groupValues?.get(1)?.toIntOrNull() })
            }
            activity.runOnUiThread {
                busy = false
                if (ticket == generation && activity.active && !activity.isFinishing && !activity.isDestroyed && result.isSuccess)
                    state.value = result.getOrNull()
            }
        }
    }
}

@Composable internal fun ForegroundUpdateBanner(snapshot: UpdateBannerSnapshot?, onDetails: () -> Unit, onInstall: () -> Unit) {
    if (snapshot == null) return
    val c = MaterialTheme.colorScheme
    Surface(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 5.dp),
        shape = MaterialTheme.shapes.large, color = c.primaryContainer, contentColor = c.onPrimaryContainer) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text("Nova atualização · ${snapshot.version}", style = MaterialTheme.typography.titleSmall)
            Text(snapshot.detail, style = MaterialTheme.typography.bodySmall)
            snapshot.progress?.let { LinearProgressIndicator(progress = { it.coerceIn(0, 100) / 100f }, modifier = Modifier.fillMaxWidth()) }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (snapshot.ready) Button(onClick = onInstall) { Text("Instalar") }
                TextButton(onClick = onDetails) { Text("Detalhes") }
            }
        }
    }
}
