package alsistemas.uaicelular.ui

import android.widget.LinearLayout
import alsistemas.uaicelular.core.SettingsStore
import alsistemas.uaicelular.service.MonitorService

/** Opt-in local: não abre servidor nem concede acessos remotos. */
internal fun MainActivity.fillLocalBatterySettings(layout: LinearLayout) {
    val enabled = SettingsStore.localBatteryMonitoring(this)
    val remote = MonitorService.isServiceActive
    val active = MonitorService.isBatteryMonitoringActive
    layout.addView(energyCompose {
        LocalBatterySettingsContent(enabled, active, remote,
            onToggle = {
                val next = !SettingsStore.localBatteryMonitoring(this)
                SettingsStore.setLocalBatteryMonitoring(this, next)
                runCatching { MonitorService.refreshModes(this) }.onFailure {
                    SettingsStore.setLocalBatteryMonitoring(this, !next)
                    message("O Android recusou iniciar o acompanhamento: ${it.message}")
                }
                render()
            },
            onHistory = {
                batteryRemote = false
                navigateMainTab(5)
            },
            onRestrictions = { openSettingsSection("power") })
    })
}
