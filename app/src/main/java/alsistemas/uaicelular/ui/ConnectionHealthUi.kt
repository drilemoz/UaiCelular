package alsistemas.uaicelular.ui

import android.widget.LinearLayout
import alsistemas.uaicelular.R
import alsistemas.uaicelular.core.ConnectionHealthMath
import alsistemas.uaicelular.core.ConnectionHealthMonitor
import alsistemas.uaicelular.core.ConnectionHealthStore
import alsistemas.uaicelular.core.RecentDevices
import alsistemas.uaicelular.core.SettingsStore
import alsistemas.uaicelular.service.ConnectionHealthScheduler
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.concurrent.thread

internal fun MainActivity.openConnectionDiagnostics() {
    openSettingsModule()
    openSettingsSection("connection")
}

/** Sem afirmar "conectado permanentemente": relatório apenas de tentativas executadas. */
internal fun MainActivity.fillConnectionHealthSettings(layout: LinearLayout) {
    val host = SettingsStore.getRemoteHost(this)
    val enabled = ConnectionHealthStore.enabled(this)
    val status = ConnectionHealthStore.status(this, host)
    val recent = status.samples.filter { it.atMs >= System.currentTimeMillis() - 24L * 60 * 60_000L }
    val summary = ConnectionHealthMath.summarize(recent)
    val name = RecentDevices.list(this).firstOrNull { it.host == host }?.name ?: host
    val entries = mutableListOf<Pair<String, String>>()
    fun item(title: String, value: String) { entries.add(title to value) }
    val fmt = SimpleDateFormat("dd/MM HH:mm:ss", Locale.getDefault())
    val recentState = when {
        host.isBlank() -> "Sem aparelho"
        status.failureStreak >= ConnectionHealthMath.ALERT_AFTER_FAILURES -> "Sem resposta confirmada"
        else -> ConnectionHealthMath.connectionLabel(status.lastSuccessMs, System.currentTimeMillis())
    }
    item("Última resposta", if (status.lastSuccessMs > 0) fmt.format(Date(status.lastSuccessMs)) else "Nenhuma")
    item("Última tentativa", if (status.lastAttemptMs > 0) fmt.format(Date(status.lastAttemptMs)) else "Nenhuma")
    item("Latência da última resposta", status.lastRttMs?.let { "$it ms" } ?: "Não disponível")
    val availability = summary.availabilityPercent?.let { "%.1f%%".format(Locale.ROOT, it) } ?: "Sem amostras"
    item("Tentativas confirmadas", "${summary.attempts} (${summary.succeeded} respostas / ${summary.failed} falhas)")
    item("Latência média", summary.meanRttMs?.let { "$it ms" } ?: "Não disponível")
    item("Falhas consecutivas", "${status.failureStreak}")
    item("Intervalos sem amostra", "${summary.missedWindows}")
    item("Maior sequência de falhas observada", if (summary.longestObservedFailureMs > 0)
        "${summary.longestObservedFailureMs / 1_000} s entre sondagens" else "Não calculada")
    val failureReason = status.lastReason.takeIf { it.isNotBlank() && status.failureStreak > 0 }
    val bars = ConnectionHistoryDisplay.symbols(recent)
    layout.addView(energyCompose {
        ConnectionHealthReport(
            device = if (host.isBlank()) "Nenhum aparelho selecionado" else "Aparelho: $name",
            recentState = recentState,
            availability = availability,
            entries = entries,
            failureReason = failureReason,
            history = bars,
            count = recent.takeLast(20).size
        )
    })
    sectionGap(layout, 14)

    layout.addView(settingsDetailRow(R.drawable.ic_activity, "Diagnóstico com o app aberto",
        if (enabled) "Ativo, consulta leve a cada ~30 s (Controle reaproveita as consultas)" else "Desligado",
        badge = SettingsBadgeKind.forEnabled(enabled)) {
        ConnectionHealthStore.setEnabled(this, !enabled)
        ConnectionHealthScheduler.refresh(this)
        openSettingsSection("connection")
    })
    sectionGap(layout, 8)
    val bg = ConnectionHealthStore.backgroundEnabled(this)
    layout.addView(settingsDetailRow(R.drawable.ic_activity, "Verificar em segundo plano",
        if (bg) "JobScheduler ~15 min; pode atrasar conforme Android" else "Desligado para economizar energia",
        badge = SettingsBadgeKind.forEnabled(bg)) {
        ConnectionHealthStore.setBackgroundEnabled(this, !bg)
        ConnectionHealthScheduler.refresh(this)
        openSettingsSection("connection")
    })
    sectionGap(layout, 8)
    val alerts = ConnectionHealthStore.alertsEnabled(this)
    layout.addView(settingsDetailRow(R.drawable.ic_bell, "Avisos de queda e recuperação",
        if (alerts) "Avisa após 3 falhas e quando voltar a responder" else "Notificações desativadas",
        badge = SettingsBadgeKind.forEnabled(alerts)) {
        ConnectionHealthStore.setAlertsEnabled(this, !alerts)
        openSettingsSection("connection")
    })
    sectionGap(layout, 10)
    layout.addView(settingsDetailButton("Verificar agora e tentar reconectar") {
        if (host.isBlank() || RecentDevices.key(this, host) == null) {
            showAppNotice("Diagnóstico", "Selecione e pareie um aparelho primeiro.")
        } else {
            val application = applicationContext
            thread(name = "UaiCelular-manual-health") {
                val response = ConnectionHealthMonitor.probe(application, forceRecovery = true)
                handler.post {
                    if (!isFinishing && !isDestroyed) {
                        if (response.changedHost) remoteConnection.select("Chave salva")
                        openSettingsSection("connection")
                        showAppNotice("Verificação concluída", if (response.ok)
                            "Resposta autenticada: ${response.rttMs ?: 0} ms" +
                                (if (response.changedHost) ". Outro endereço salvo foi recuperado." else ".")
                            else "Sem resposta do aparelho. Confira a rede e o serviço Monitorado. " +
                                "A descoberta automática só testa endereços já pareados com a mesma chave.")
                    }
                }
            }
        }
    })
    sectionGap(layout, 8)
    layout.addView(settingsDetailButton("Limpar histórico deste aparelho") {
        showAppConfirm("Apagar histórico de conexão?",
            "Apaga somente os resultados e falhas registrados para o endereço selecionado, sem remover o pareamento.",
            R.drawable.ic_activity, "Limpar histórico") {
            ConnectionHealthStore.clear(this, host)
            openSettingsSection("connection")
        }
    })
}
