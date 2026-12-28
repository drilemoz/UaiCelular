package alsistemas.uaicelular.ui

import alsistemas.uaicelular.core.BatteryHistoryEvents
import alsistemas.uaicelular.core.BatterySessionStore
import alsistemas.uaicelular.service.MonitorService
import java.util.concurrent.Executors

/** Histórico local enquanto a Activity estiver visível, sem iniciar serviço ou rede. */
internal class VisibleBatteryHistory(private val activity: MainActivity) {
    private val executor = Executors.newSingleThreadExecutor()
    private fun refresh(): Unit = with(activity) {
        if (active && mode == 5 && !batteryRemote && batterySection != "testes" &&
            activeUiDialog?.isShowing != true) refreshLocalEnergyOverview()
    }
    private val events = BatteryHistoryEvents(activity, executor,
        allowed = { activity.active && !MonitorService.isBatteryMonitoringActive },
        onCollected = { refresh() }, onObserved = {
            if (MonitorService.isBatteryMonitoringActive) activity.handler.postDelayed({ refresh() }, 500L)
        })
    fun start() = events.start(periodic = true)
    fun stop() {
        events.stop()
        if (!MonitorService.isBatteryMonitoringActive) executor.execute {
            if (!MonitorService.isBatteryMonitoringActive) runCatching {
                BatterySessionStore.pauseVisibleCollection(activity.applicationContext)
            }
        }
    }
    fun close() {
        events.stop()
        executor.shutdown()
    }
}
