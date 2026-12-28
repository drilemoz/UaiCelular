package alsistemas.uaicelular.service

import android.app.job.JobParameters
import android.app.job.JobService
import alsistemas.uaicelular.core.RecentDevices
import alsistemas.uaicelular.core.SettingsStore
import alsistemas.uaicelular.core.ControllerHealthAlerts
import alsistemas.uaicelular.transport.RemoteClient
import kotlin.concurrent.thread
import java.security.MessageDigest

/** Poll somente de aparelho salvo escolhido, nunca tenta reiniciar monitoramento sem autorização. */
class RemoteHealthJobService : JobService() {
    @Volatile private var stopped = false
    override fun onStartJob(params: JobParameters): Boolean {
        if (!SettingsStore.controllerHealthAlerts(this) && !SettingsStore.controllerNotificationAlerts(this)) return false
        stopped = false
        thread(name = "UaiCelular-health-job") {
            try {
                val host = SettingsStore.getRemoteHost(applicationContext)
                val key = RecentDevices.key(applicationContext, host)
                if (!stopped && host.isNotBlank() && key != null) {
                    runCatching {
                        RemoteClient.snapshot(host, key, applicationContext,
                            includeCallAlerts = SettingsStore.controllerNotificationAlerts(applicationContext) &&
                                SettingsStore.controllerCallAlerts(applicationContext))
                    }
                        .onSuccess { snap -> if (!stopped &&
                            SettingsStore.getRemoteHost(applicationContext) == host &&
                            RecentDevices.key(applicationContext, host)?.let { MessageDigest.isEqual(it, key) } == true) {
                            ControllerHealthAlerts.onSnapshot(applicationContext, host, snap)
                            alsistemas.uaicelular.core.ControllerBatteryEvents.onReport(applicationContext, host, snap)
                            alsistemas.uaicelular.core.RemoteEventAlerts.onSnapshot(applicationContext, host, snap, key)
                            alsistemas.uaicelular.core.ControllerRemoteTelemetry.onSnapshot(applicationContext, host, snap)
                        } }
                }
            } finally { if (!stopped) jobFinished(params, false) }
        }
        return true
    }
    override fun onStopJob(params: JobParameters): Boolean {
        stopped = true
        return false
    }
}
