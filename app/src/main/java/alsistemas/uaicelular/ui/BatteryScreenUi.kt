package alsistemas.uaicelular.ui

import android.content.Intent
import android.graphics.Canvas
import android.graphics.Paint
import android.content.Context
import android.view.View
import android.widget.LinearLayout
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.foundation.layout.*
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import alsistemas.uaicelular.R
import alsistemas.uaicelular.core.BatteryLabStore
import alsistemas.uaicelular.core.BatteryHistoryMath
import alsistemas.uaicelular.core.BatteryGoalAlerts
import alsistemas.uaicelular.core.BatteryPresentationMath
import alsistemas.uaicelular.core.BatteryTelemetry
import alsistemas.uaicelular.core.ControllerBatteryEvents
import alsistemas.uaicelular.core.RecentDevices
import alsistemas.uaicelular.core.SettingsStore
import alsistemas.uaicelular.service.MonitorService
import alsistemas.uaicelular.transport.RemoteClient
import org.json.JSONObject
import org.json.JSONArray
import java.security.MessageDigest
import kotlin.concurrent.thread
import java.util.Locale

private const val SESSION_RECENT_MS = 150_000L
private const val REMOTE_REPORT_RECENT_MS = 180_000L

internal fun MainActivity.renderBatteryScreen() {
    val host = SettingsStore.getRemoteHost(this)
    val paired = host.isNotBlank() && RecentDevices.key(this, host) != null
    if (batteryRemote && !paired) {
        batteryRemote = false
        batteryData = null
        batteryError = null
    }
    if (!batteryRemote) {
        batteryData = BatteryLabStore.report(this)
        batteryDataHost = ""
    } else if (batteryDataHost != host) {
        batteryData = null
        batteryDataHost = host
        batteryError = null
        batteryLoading = false
    }

    val data = batteryData
    val battery = data?.optJSONObject("battery")
    val goals = data?.optJSONObject("goalAlerts")
    val automatic = data?.optJSONObject("automatic")
    val running = data?.optJSONObject("active")
    renderEnergyHeader { batteryMenuOptions(batteryData?.optJSONObject("battery"), batteryData?.optJSONObject("goalAlerts")) }

    content.addView(energyCompose {
        EnergyNavigation(batterySection, batteryRemote, paired,
            onSection = { batterySection = it; render() },
            onSource = { remote -> if (!remote || paired) selectBatteryDevice(remote) })
    })

    val now = System.currentTimeMillis()
    val reportedAt = data?.optLong("reportedAt", 0L) ?: 0L
    val remoteRecent = BatteryDashboardPolicy.isRecent(now, reportedAt, REMOTE_REPORT_RECENT_MS)
    if (batteryRemote) {
        gap(4)
        renderBatteryRemoteStatus(reportedAt, remoteRecent)
        if (data == null && !batteryLoading && batteryError == null)
            content.post { if (active && mode == 5 && batteryRemote) queryBatteryReport() }
    }
    batteryError?.let { error -> content.addView(energyCompose { EnergyNotice(error, warning = true) }) }

    gap(4)

    when (batterySection) {
        "testes" -> {
            if (running != null && !batteryRemote && !MonitorService.isBatteryMonitoringActive)
                content.addView(energyCompose { EnergyNotice("Coleta pausada. Ative o Monitorado ou a coleta contínua local.", warning = true) })
            renderBatteryTests(running)
        }
        "historico" -> renderBatteryHistory(data?.optJSONArray("history") ?: JSONArray(), automatic)
        else -> {
            val session = automatic?.optJSONObject("active")
            if (battery != null) {
                val fresh = !batteryRemote || (remoteRecent && batteryError == null)
                renderBatteryOverview(battery, session, goals, now, fresh, if (!batteryRemote) energyRefreshKey(data, paired) else null)
            } else if (!batteryRemote) {
                content.addView(energyCompose { EnergyEmptyState("Leitura da bateria indisponível.", "Aguarde uma nova leitura do Android.") })
            }
            if (running != null) {
                gap(6)
                val paused = !batteryRemote && !MonitorService.isBatteryMonitoringActive
                val title = if (paused) "Teste com coleta pausada" else "Ver teste em andamento"
                content.addView(energyCompose {
                    EnergyHistoryRow(R.drawable.ic_activity, title, batteryKind(running.optString("kind"))) {
                        batterySection = "testes"
                        render()
                    }
                }.apply { tag = title })
            }
        }
    }
}

private fun MainActivity.renderBatteryRemoteStatus(reportedAt: Long, recent: Boolean) {
    val status = when {
        batteryLoading -> "Consultando aparelho remoto…"
        reportedAt <= 0 -> "Nenhuma leitura remota"
        batteryError != null || !recent -> "Última leitura às ${formatBatteryTime(reportedAt)} · anterior"
        else -> "Atualizado às ${formatBatteryTime(reportedAt)}"
    }
    val loading = batteryLoading
    content.addView(energyCompose {
        EnergyRemoteStatus(status, loading) {
            if (!batteryLoading) { queryBatteryReport(); render() }
        }
    })
}

private fun MainActivity.batteryMenuOptions(battery: JSONObject?, goals: JSONObject?): List<EnergyMenuOption> {
    val options = mutableListOf<EnergyMenuOption>()
    fun option(title: String, action: () -> Unit) { options.add(EnergyMenuOption(title, action)) }
    if (goals != null) option("Metas e alertas") { showBatteryAlertDialog(goals) }
    if (battery != null) option("Diagnóstico elétrico") { showBatteryCurrentDiagnostic(battery) }
    if (!batteryRemote) {
        val enabled = SettingsStore.localBatteryMonitoring(this)
        option(if (enabled) "Pausar coleta contínua local" else "Ativar coleta contínua local") {
            val next = !SettingsStore.localBatteryMonitoring(this)
            SettingsStore.setLocalBatteryMonitoring(this, next)
            runCatching { MonitorService.refreshModes(this) }.onFailure {
                SettingsStore.setLocalBatteryMonitoring(this, !next)
                message("Não foi possível ajustar a coleta contínua: ${it.message}")
            }
            render()
        }
    }
    if (batteryRemote && !SettingsStore.controllerHealthAlerts(this)) {
        option("Ativar alertas neste controlador") {
            SettingsStore.setControllerHealthAlerts(this, true)
            render()
        }
    }
    return options
}

internal data class EnergyOverviewFrame(val battery: JSONObject, val session: JSONObject?, val goals: JSONObject?,
    val now: Long, val fresh: Boolean)

private fun MainActivity.energyRefreshKey(data: JSONObject?, paired: Boolean): EnergyRefreshKey {
    val running = data?.optJSONObject("active")
    return EnergyRefreshKey(paired, running?.optString("id"), running?.optString("kind"),
        running != null && !MonitorService.isBatteryMonitoringActive,
        data?.optJSONObject("automatic")?.optJSONObject("active") != null)
}

/** Atualiza somente o resumo local quando a estrutura de ações não mudou. */
internal fun MainActivity.refreshLocalEnergyOverview() {
    val state = energyOverviewState
    if (batteryRemote || batterySection != "resumo" || state == null || batteryLoading || batteryError != null) {
        render(); return
    }
    val data = BatteryLabStore.report(this)
    val host = SettingsStore.getRemoteHost(this)
    val paired = host.isNotBlank() && RecentDevices.key(this, host) != null
    val battery = data.optJSONObject("battery")
    if (battery == null || energyOverviewKey != energyRefreshKey(data, paired)) { render(); return }
    batteryData = data
    batteryDataHost = ""
    refreshPermissionsNotice()
    state.value = EnergyOverviewFrame(battery, data.optJSONObject("automatic")?.optJSONObject("active"),
        data.optJSONObject("goalAlerts"), System.currentTimeMillis(), true)
}

private fun MainActivity.renderBatteryOverview(battery: JSONObject, session: JSONObject?, goals: JSONObject?,
    now: Long, fresh: Boolean, key: EnergyRefreshKey?) {
    val state = mutableStateOf(EnergyOverviewFrame(battery, session, goals, now, fresh))
    energyOverviewState = state
    energyOverviewKey = key
    content.addView(energyCompose { BatteryOverviewContent(state.value) }.apply {
        if (session != null) tag = "Ver sessão"
    })
}

@Composable private fun MainActivity.BatteryOverviewContent(frame: EnergyOverviewFrame) {
    val (battery, session, goals, now, fresh) = frame
    val level = battery.optInt("levelPercent", -1)
    val status = battery.optInt("statusCode", -1)
    val plugged = battery.optInt("pluggedCode", -1)
    val current = battery.safeDouble("currentMa")
    val temp = battery.safeDouble("temperatureC")
    val source = battery.optString("powerSource", "").takeUnless { it.isBlank() || it == "null" }
    val kind = session?.optString("kind").orEmpty()
    val sessionMatches = session != null &&
        BatteryDashboardPolicy.matchesSession(status, plugged, level, kind, session.optInt("finalPercent", -1))
    val forecast = if (session != null && fresh) {
        when {
            !BatteryDashboardPolicy.isRecent(now, session.optLong("lastWall"), SESSION_RECENT_MS) ->
                "Sessão sem leituras recentes"
            !sessionMatches ->
                "Aguardando nova leitura da sessão"
            else -> session.optLong("forecastMinutes", -1L).let { minutes ->
                BatteryDashboardPolicy.forecastLabel(kind, minutes)?.let { label ->
                    if (minutes > 0) "$label · por volta de " + java.text.SimpleDateFormat("HH:mm", Locale.getDefault())
                        .format(java.util.Date(session.optLong("lastWall") + minutes * 60_000L)) else label
                } ?: "Sem dados suficientes para estimar"
            }
        }
    } else null
    val voltage = battery.optInt("voltageMv", -1)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        EnergyOverview(
            level = level, status = battery.optString("state", "Desconhecido"), source = source,
            forecast = forecast, fresh = fresh,
            direction = BatteryPresentationMath.directionLabel(current, status),
            flow = BatteryPresentationMath.visualCurrentMa(current, status),
            metrics = listOf(
                EnergyMetric("Corrente líquida", BatteryPresentationMath.currentText(current, status), R.drawable.ic_activity, 0),
                EnergyMetric("Potência líquida", BatteryPresentationMath.powerText(voltage, current, status), R.drawable.ic_power, 1),
                EnergyMetric("Temperatura", temp?.let { "%.1f °C".format(Locale.getDefault(), it) } ?: "—", R.drawable.ic_battery, 2),
                EnergyMetric("Tensão", voltage.takeIf { it in 2000..6000 }?.let { "%.2f V".format(Locale.getDefault(), it / 1000.0) } ?: "—", R.drawable.ic_battery_charging, 3)
            )
        )
        battery.optString("currentWarning", "").takeUnless { it.isBlank() || it == "null" }?.let { warning ->
            val compactWarning = when {
                BatteryPresentationMath.isVisuallyAdjusted(current, status) -> "Sinal de corrente ajustado na tela. Veja o diagnóstico."
                status == 2 && current != null && current < 0 -> "Android indica carga, mas a corrente líquida está negativa."
                else -> warning
            }
            EnergyNotice(compactWarning, warning = true)
        }
        if (fresh && goals != null) {
            val low = goals.optInt("lowPercent", -1)
            val hot = goals.optInt("hotC", -1)
            val warnings = listOfNotNull(
                "Bateria no alerta de carga baixa".takeIf { status != 2 && low in 5..40 && level in 0..low },
                "Temperatura no limite de alerta ou acima".takeIf { temp != null && hot in 38..55 && temp >= hot }
            )
            if (warnings.isNotEmpty()) {
                EnergyNotice(warnings.joinToString(" · "), warning = true)
            }
        }
        if (session != null) {
            val allowForecast = fresh && sessionMatches
            BatterySessionCards(session,
                title = if (kind == "CHARGE") "Carregamento" else "Descarga",
                since = formatDate(session.optLong("startedAt")),
                levels = "${session.batteryPercent("initialPercent")} → ${session.batteryPercent("finalPercent")}" +
                    " (${session.batteryProgress()})",
                duration = batteryDuration(session.optLong("durationMs")),
                onInfo = { showAppNotice("Detalhes da sessão",
                    automaticSessionDetail(session, allowForecast).first, R.drawable.ic_info) },
                onChart = {
                    val (wrapper, body) = dialogWrapper()
                    showBatteryChartSelector(body, session)
                    showManagedDialog(themedPopup(this@BatteryOverviewContent).setTitle("Gráficos da sessão")
                        .setView(wrapper).setNegativeButton("Fechar", null).create())
                },
                onShare = { shareBatteryReport(automaticSessionDetail(session, allowForecast).first, "Compartilhar sessão") })
        }
    }
}

private fun formatBatteryTime(timestamp: Long): String =
    java.text.SimpleDateFormat("HH:mm", Locale.getDefault()).format(java.util.Date(timestamp))

/** O atalho entra na aba existente. Controles de gravação/alerta continuam no fluxo normal. */
internal fun MainActivity.openBatterySearchDestination(destination: FunctionDestination.Battery) {
    val host = SettingsStore.getRemoteHost(this)
    if (destination.remote == true && (host.isBlank() || RecentDevices.key(this, host) == null)) {
        showConnectionChooser()
        return
    }
    batterySection = destination.page.tab
    if (destination.page == BatterySearchPage.HISTORY) {
        batteryHistoryType = "ALL"
        batteryHistoryPeriod = "ALL"
    }
    if (mode != 5) {
        if (destination.remote != null) batteryRemote = destination.remote
        navigateMainTab(5)
    } else if (destination.remote != null && destination.remote != batteryRemote) {
        selectBatteryDevice(destination.remote)
    } else render()
    val data = batteryData
    when (destination.page) {
        BatterySearchPage.DIAGNOSTIC -> data?.optJSONObject("battery")?.let { showBatteryCurrentDiagnostic(it) }
        BatterySearchPage.GOALS -> data?.optJSONObject("goalAlerts")?.let { showBatteryAlertDialog(it) }
        BatterySearchPage.SESSION -> focusFunctionRow(listOf("Ver sessão"))
        else -> destination.focus?.let { focusFunctionRow(listOf(it)) }
    }
}

private fun MainActivity.selectBatteryDevice(remote: Boolean) {
    if (remote == batteryRemote) return
    batteryRemote = remote
    batteryData = null
    batteryDataHost = ""
    batteryError = null
    batteryLoading = false
    batteryRequestGeneration++
    render()
}

/** Não aceite resposta tardia de outro host, chave revogada ou Activity pausada. */
internal fun MainActivity.queryBatteryReport(action: String = "status", kind: String = "", sky: String = "",
    panelWatts: Int = 0, minutes: Int = 0, screen: String = "NAO_INFORMADA",
    goalPercent: Int = 80, lowPercent: Int = 20, hotC: Int = 43) {
    if (batteryLoading && action == "status") return
    if (action != "status") batteryLoading = true else if (!batteryLoading) batteryLoading = true
    val remote = batteryRemote
    val host = if (remote) SettingsStore.getRemoteHost(this) else ""
    val key = if (remote && host.isNotBlank()) RecentDevices.key(this, host) else null
    val method = remoteConnection.method
    val token = ++batteryRequestGeneration
    batteryError = null
    thread(name = "UaiCelular-battery-lab") {
        val result = runCatching {
            if (remote) {
                check(key != null) { "Aparelho remoto não pareado." }
                RemoteClient.batteryLab(host, key, applicationContext, method,
                    action, kind, sky, panelWatts, minutes, screen, goalPercent, lowPercent, hotC)
            } else {
                when (action) {
                    "start" -> {
                        check(MonitorService.isBatteryMonitoringActive) { "Ative a coleta contínua local para iniciar o teste." }
                        BatteryLabStore.begin(applicationContext, kind, sky, panelWatts, minutes, screen)
                    }
                    "stop" -> BatteryLabStore.end(applicationContext)
                    "alerts" -> BatteryGoalAlerts.configure(applicationContext, goalPercent, lowPercent, hotC)
                }
                BatteryLabStore.report(applicationContext)
            }
        }
        handler.post {
            if (token != batteryRequestGeneration || mode != 5 || isFinishing || isDestroyed ||
                batteryRemote != remote || (remote && SettingsStore.getRemoteHost(this) != host)) return@post
            batteryLoading = false
            if (remote && (key == null || RecentDevices.key(this, host)?.let { MessageDigest.isEqual(key, it) } != true)) {
                batteryData = null
                batteryError = "Pareamento alterado: descarte a resposta anterior."
            } else result.onSuccess {
                if (remote) ControllerBatteryEvents.onReport(applicationContext, host, it)
                batteryData = it
                batteryDataHost = host
                batteryError = null
            }.onFailure {
                batteryError = it.message ?: "Falha na leitura da bateria."
            }
            render()
        }
    }
}

private fun MainActivity.showBatteryCurrentDiagnostic(battery: JSONObject) {
    val rawNow = battery.optInt("rawNowMicroA", Int.MIN_VALUE).takeIf { it != Int.MIN_VALUE }
    val rawAverage = battery.optInt("rawAverageMicroA", Int.MIN_VALUE).takeIf { it != Int.MIN_VALUE }
    val counter = battery.optInt("chargeCounterMicroAh", -1).takeIf { it >= 0 }
    val counterWindow = battery.optLong("counterWindowMs", -1L).takeIf { it > 0 }
    val (wrapper, body) = dialogWrapper()
    val selected = battery.safeDouble("currentMa")
    val statusCode = battery.optInt("statusCode", -1).takeIf { it >= 0 }
    val visualCurrent = BatteryPresentationMath.visualCurrentMa(selected, statusCode)
    val voltageMv = battery.optInt("voltageMv", -1)
    val origin = battery.optString("currentSource", "NONE")
    val summary = listOf(
        "Corrente líquida" to BatteryPresentationMath.signedText(visualCurrent, 1, "mA"),
        "Potência líquida" to BatteryPresentationMath.powerText(voltageMv, selected, statusCode),
        "Origem da corrente" to BatteryPresentationMath.sourceLabel(origin)
    )
    val raw = listOf(
        "Tensão da bateria" to (voltageMv.takeIf { it > 0 }?.let { "$it mV" } ?: "Indisponível"),
        "Corrente instantânea Android" to (battery.safeDouble("instantMa")?.let { "%+.1f mA".format(Locale.getDefault(), it) } ?: "Indisponível"),
        "Corrente média Android" to (battery.safeDouble("averageMa")?.let { "%+.1f mA".format(Locale.getDefault(), it) } ?: "Indisponível"),
        "Média pelo contador de carga" to (battery.safeDouble("counterMeanMa")?.let { "%+.1f mA".format(Locale.getDefault(), it) } ?: "Indisponível"),
        "Janela do contador" to (counterWindow?.let { batteryDuration(it) } ?: "Indisponível"),
        "CURRENT_NOW bruto" to (rawNow?.let { "$it µA" } ?: "Indisponível"),
        "CURRENT_AVERAGE bruto" to (rawAverage?.let { "$it µA" } ?: "Indisponível"),
        "CHARGE_COUNTER bruto" to (counter?.let { "$it µAh" } ?: "Indisponível"),
        "Origem selecionada" to origin
    )
    val notes = listOfNotNull(
        battery.optString("currentWarning", "").takeUnless { it.isBlank() || it == "null" },
        "São medidas da bateria, não da geração do painel solar."
    )
    val rawNotes = listOfNotNull(
        "O contador precisa de ≥90 s de amostras válidas.".takeIf { counterWindow == null },
        battery.optString("currentDiagnostic", "Leitura indisponível"),
        "O painel ajusta apenas o sinal exibido na descarga. O valor bruto do Android não é alterado."
            .takeIf { BatteryPresentationMath.isVisuallyAdjusted(selected, statusCode) },
        "Sinais e unidades vêm do Android. Não há correção automática de unidades do fabricante."
    )
    body.addView(energyCompose { EnergyElectricalDiagnostic(summary, raw, notes, rawNotes) })
    showManagedDialog(themedPopup(this).setView(wrapper).setPositiveButton("Fechar", null).create())
}

private fun JSONObject.safeDouble(name: String): Double? =
    if (isNull(name) || !has(name)) null else optDouble(name).takeIf { it.isFinite() }

private fun MainActivity.renderBatteryTests(active: JSONObject?) {
    content.addView(energyCompose { EnergySectionHeading("Testes", "Escolha uma medição") })
    if (active != null) {
        if (!batteryRemote) batteryData?.optJSONObject("battery")?.let { snapshot ->
            if (snapshot.optInt("statusCode") == 2 && (snapshot.safeDouble("currentMa") ?: 0.0) < 0.0)
                content.addView(energyCompose { EnergyNotice("Conectado, mas perdendo energia líquida da bateria. Confira sol, cabo e consumo.", warning = true) })
        }
        renderBatteryActive(active)
        return
    }
    if (!batteryRemote && !MonitorService.isBatteryMonitoringActive) renderLocalCollectionHint(forTest = true)
    val options = listOf(
        EnergyOption("SOLAR", "Solar", "Carga com painel", R.drawable.ic_power),
        EnergyOption("ELECTRIC", "Elétrico", "Carga pela fonte", R.drawable.ic_battery_charging),
        EnergyOption("DISCHARGE", "Consumo", "Descarga da bateria", R.drawable.ic_battery),
        EnergyOption("AUTO", "Carga automática", "Até 100% ou desconectar", R.drawable.ic_activity)
    )
    content.addView(energyCompose {
        EnergyTestOptions(options, onSelect = { kind ->
            if (!batteryRemote && !MonitorService.isBatteryMonitoringActive) {
                message("Ative a coleta contínua local acima antes de iniciar o teste.")
            } else showBatteryStartDialog(kind)
        })
    })
}

/** A coleta contínua permanece opt-in local, sem iniciar o servidor remoto. */
private fun MainActivity.renderLocalCollectionHint(forTest: Boolean) {
    if (batteryRemote || MonitorService.isBatteryMonitoringActive) return
    content.addView(energyCompose {
        EnergyCollectionHint(forTest, SettingsStore.localBatteryMonitoring(this@renderLocalCollectionHint)) {
            openSettingsModule()
            openSettingsSection("battery_local")
        }
    })
    gap(6)
}

private fun MainActivity.showBatteryStartDialog(kind: String) {
    val (wrapper, body) = dialogWrapper()
    lateinit var dialog: android.app.AlertDialog
    body.addView(energyCompose {
        EnergyStartForm(kind, "Iniciar ${batteryKind(kind)}", { dialog.dismiss() }, remote = batteryRemote) { sky, panel, duration, screen ->
            dialog.dismiss()
            queryBatteryReport("start", kind, sky, panel, duration, screen)
        }
    })
    dialog = themedPopup(this).setView(wrapper).create()
    showManagedDialog(dialog)
    dialog.window?.setSoftInputMode(
        android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE or
            android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE)
}

private fun MainActivity.renderBatteryActive(session: JSONObject) {
    val solarAction: (() -> Unit)? = if (session.optString("kind") == "SOLAR" && !batteryRemote && session.optBoolean("active")) {
        { showBatterySolarReadingDialog(session) }
    } else null
    content.addView(energyCompose {
        EnergyActiveSession(energySession(session, batteryKind(session.optString("kind"))),
            energySessionStats(session), solarAction,
            onReport = { showBatteryReportDialog(session) },
            onFinish = {
                showAppConfirm("Finalizar teste?", "As medições acumuladas serão preservadas no aparelho selecionado.",
                    confirmText = "Finalizar") { queryBatteryReport("stop") }
            })
    })
}

/** Leituras do XL4015 são anotadas manualmente e jamais substituem as medidas Android. */
private fun MainActivity.showBatterySolarReadingDialog(session: JSONObject) {
    if (batteryRemote || session.optString("kind") != "SOLAR" || !session.optBoolean("active")) return
    val (wrapper, body) = dialogWrapper()
    lateinit var dialog: android.app.AlertDialog
    body.addView(energyCompose {
        EnergySolarForm({ dialog.dismiss() }) { reading ->
            dialog.dismiss()
            thread(name = "UaiCelular-solar-manual") {
                val result = runCatching { BatteryLabStore.recordSolarUsb(applicationContext, session.optString("id"), reading) }
                handler.post {
                    if (isFinishing || isDestroyed) return@post
                    result.onSuccess { if (!batteryRemote && mode == 5) queryBatteryReport() }
                        .onFailure { showAppNotice("Não foi possível salvar", it.message ?: "Tente novamente.") }
                }
            }
        }
    })
    dialog = themedPopup(this).setView(wrapper).create()
    showManagedDialog(dialog)
    dialog.window?.setSoftInputMode(
        android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE or
            android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE)
}

private fun batteryKind(kind: String): String = when (kind) {
    "SOLAR" -> "Solar"
    "ELECTRIC" -> "Elétrico"
    "DISCHARGE" -> "Consumo"
    "AUTO" -> "Automático"
    else -> "Não identificado"
}

private fun batteryDuration(ms: Long): String = BatteryDashboardPolicy.durationLabel(ms)

private fun JSONObject.batteryPercent(field: String): String =
    optInt(field, -1).takeIf { it in 0..100 }?.let { "$it%" } ?: "—"

private fun JSONObject.batteryHistorySession(): BatteryHistoryMath.Session {
    val duration = optLong("durationMs", 0L).coerceAtLeast(0L)
    return BatteryHistoryMath.Session(
        kind = optString("kind", ""),
        startedAt = optLong("startedAt", 0L), endedAt = optLong("endedAt", 0L),
        durationMs = duration,
        observedMs = (duration - optLong("unknownMs", duration).coerceAtLeast(0L)).coerceAtLeast(0L),
        initialPercent = optInt("initialPercent", -1).takeIf { it in 0..100 },
        finalPercent = optInt("finalPercent", -1).takeIf { it in 0..100 },
        sky = optString("sky", ""), panelWatts = optInt("panelWatts", 0),
        screen = optString("screen", "NAO_INFORMADA")
    )
}

private fun JSONObject.batteryProgress(): String {
    val first = optInt("initialPercent", -1)
    val last = optInt("finalPercent", -1)
    return if (first in 0..100 && last in 0..100) "%+d p.p.".format(Locale.getDefault(), last - first)
        else "Variação indisponível"
}

private data class CurrentExtremes(val minMa: Double?, val maxMa: Double?, val meanMa: Double?)

private fun JSONObject.currentExtremes(): CurrentExtremes {
    val points = optJSONArray("points") ?: return CurrentExtremes(null, null, safeDouble("meanChargeMa"))
    val values = buildList {
        for (i in 0 until points.length()) {
            val value = points.optJSONObject(i)?.safeDouble("ma")
            if (value != null && value.isFinite()) add(value)
        }
    }
    if (values.isEmpty()) return CurrentExtremes(null, null, safeDouble("meanChargeMa"))
    val mean = safeDouble("meanChargeMa") ?: (values.sum() / values.size)
    return CurrentExtremes(values.minOrNull(), values.maxOrNull(), mean)
}

private fun MainActivity.energySessionStats(session: JSONObject): List<EnergyStatChip> {
    val current = session.currentExtremes()
    return listOfNotNull(
        EnergyStatChip("Tempo", batteryDuration(session.optLong("durationMs"))),
        current.maxMa?.let { EnergyStatChip("Maior corrente", BatteryPresentationMath.signedText(it, 0, "mA")) },
        current.minMa?.let { EnergyStatChip("Menor corrente", BatteryPresentationMath.signedText(it, 0, "mA")) }
    )
}

private fun MainActivity.energyReportStats(session: JSONObject): List<EnergyReportStat> {
    val current = session.currentExtremes()
    val average = current.meanMa?.let { BatteryPresentationMath.signedText(it, 1, "mA") } ?: "Indisponível"
    val minimum = current.minMa?.let { BatteryPresentationMath.signedText(it, 0, "mA") } ?: "Indisponível"
    val maximum = current.maxMa?.let { BatteryPresentationMath.signedText(it, 0, "mA") } ?: "Indisponível"
    val avgTemp = session.safeDouble("meanTemperatureC")?.let { "%.1f °C".format(Locale.getDefault(), it) } ?: "Indisponível"
    val maxTemp = session.safeDouble("maxTemperatureC")?.let { "%.1f °C".format(Locale.getDefault(), it) } ?: "Indisponível"
    return listOf(
        EnergyReportStat("Tempo", batteryDuration(session.optLong("durationMs"))),
        EnergyReportStat("Variação", session.batteryProgress()),
        EnergyReportStat("Corrente mínima", minimum),
        EnergyReportStat("Corrente máxima", maximum),
        EnergyReportStat("Corrente média", average),
        EnergyReportStat("Temperatura", "$avgTemp · máx. $maxTemp")
    )
}

private fun MainActivity.renderBatteryHistory(history: JSONArray, automatic: JSONObject?) {
    val kinds = listOf("ALL" to "Todos", "SOLAR" to "☀ Solar", "ELECTRIC" to "⚡ Elétrico",
        "DISCHARGE" to "Consumo", "AUTO" to "Carga auto (teste)", "CHARGE" to "Carga normal",
        "AUTO_DISCHARGE" to "Descarga normal")
    content.addView(energyCompose {
        EnergyHistoryFilters(kinds, batteryHistoryType, batteryHistoryPeriod,
            onKind = { batteryHistoryType = it; render() },
            onPeriod = { batteryHistoryPeriod = it; render() },
            reset = { batteryHistoryType = "ALL"; batteryHistoryPeriod = "ALL"; render() })
    })
    gap(4)
    if (!batteryRemote && !MonitorService.isBatteryMonitoringActive) renderLocalCollectionHint(forTest = false)
    // Mesmo relatório autenticado para o aparelho local e o remoto; filtros somente na UI.
    val visible = mutableListOf<Pair<JSONObject, Boolean>>()
    for (i in 0 until history.length()) history.optJSONObject(i)?.let { visible.add(it to false) }
    val autos = automatic?.optJSONArray("history") ?: JSONArray()
    for (i in 0 until autos.length()) autos.optJSONObject(i)?.let { visible.add(it to true) }
    val now = System.currentTimeMillis()
    val periodDays = batteryHistoryPeriod.toIntOrNull()
    val filtered = visible.filter { (item, isAuto) ->
        val kind = item.optString("kind")
        val group = if (isAuto && kind == "DISCHARGE") "AUTO_DISCHARGE" else kind
        (batteryHistoryType == "ALL" || batteryHistoryType == group) &&
            (periodDays == null || item.optLong("startedAt") >= now - periodDays * 86_400_000L)
    }.sortedByDescending { it.first.optLong("startedAt") }
    content.addView(energyCompose {
        Text("${filtered.size} de ${visible.size} sessões", style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
            color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
    })
    if (filtered.isEmpty()) {
        content.addView(energyCompose {
            EnergyEmptyState("Nenhuma sessão encontrada",
                if (visible.isEmpty()) "Novas sessões aparecerão conforme a bateria mudar de estado." else "Nenhuma sessão corresponde aos filtros.",
                if (batteryHistoryType != "ALL" || batteryHistoryPeriod != "ALL") "Limpar filtros" else null) {
                batteryHistoryType = "ALL"
                batteryHistoryPeriod = "ALL"
                render()
            }
        })
        return
    }
    val completedLabs = filtered.filter { !it.second && !it.first.optBoolean("active") }
        .map { it.first }.filter { it.optString("kind") in setOf("SOLAR", "ELECTRIC", "DISCHARGE", "AUTO") }
    if (completedLabs.size >= 2) {
        content.addView(energyCompose {
            FilledTonalButton(onClick = { showBatteryCompareDialog(completedLabs) }, modifier = Modifier.fillMaxWidth()) {
                Text("Comparar duas sessões registradas")
            }
        }.apply { tag = "Comparar duas sessões registradas" })
        gap(7)
    }
    val historyList = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    BatterySessionGrouping.group(filtered).forEach { group ->
        val (item, isAuto) = group.first()
        if (group.size > 1) {
            val sessions = group.map { it.first }
            historyList.addView(groupedHistoryRow(sessions))
            return@forEach
        }
        val labelKind = if (isAuto) when (item.optString("kind")) {
            "CHARGE" -> "Carga normal"
            "DISCHARGE" -> "Descarga normal"
            else -> "Sessão automática"
        } else batteryKind(item.optString("kind"))
        val badge = if (item.optBoolean("active")) "EM ANDAMENTO" else ""
        val rate = if (!isAuto) BatteryHistoryMath.rate(item.batteryHistorySession()) else null
        val cover = if (isAuto) item.safeDouble("coveragePercent") else
            (100.0 * BatteryHistoryMath.coverage(item.batteryHistorySession().observedMs,
                item.optLong("durationMs")))
        val progress = item.batteryProgress().takeUnless { it == "+0 p.p." }
        val note = listOfNotNull(
            badge.takeIf { it.isNotBlank() },
            progress,
            batteryDuration(item.optLong("durationMs")),
            if (cover != null && item.optLong("durationMs") > 0L) "cobertura ${"%.0f".format(Locale.getDefault(), cover)}%" else null,
            rate?.let { "${"%+.1f".format(Locale.getDefault(), it)} p.p./h" }
        ).joinToString(" · ")
        val icon = when (item.optString("kind")) {
            "SOLAR", "ELECTRIC", "CHARGE", "AUTO" -> R.drawable.ic_battery_charging
            else -> R.drawable.ic_battery
        }
        val title = "$labelKind · ${formatDate(item.optLong("startedAt"))}"
        val detail = listOf("${item.batteryPercent("initialPercent")} → ${item.batteryPercent("finalPercent")}", note)
            .filter { it.isNotBlank() }.joinToString(" · ")
        historyList.addView(energyCompose {
            EnergyHistoryRow(icon, title, detail) {
                when {
                    isAuto && item.optBoolean("active") -> { batterySection = "resumo"; render() }
                    isAuto -> showBatteryAutomaticReport(item)
                    else -> showBatteryReportDialog(item)
                }
            }
        })
    }
    content.addView(historyList)
    content.addView(energyCompose { EnergyNotice("O remoto envia até 24 testes e 24 sessões automáticas por consulta. Gráficos completos apenas quando disponíveis.") })
}

/** Um item para sessões seguidas; os registros originais continuam acessíveis ao tocar. */
private fun MainActivity.groupedHistoryRow(sessions: List<JSONObject>): android.view.View {
    val newest = sessions.first()
    val oldest = sessions.last()
    val charge = newest.optString("kind") == "CHARGE"
    val label = if (charge) "Carga normal" else "Descarga normal"
    val start = formatDate(oldest.optLong("startedAt"))
    val delta = newest.optInt("finalPercent") - oldest.optInt("initialPercent")
    val detail = listOfNotNull(
        "${oldest.batteryPercent("initialPercent")} → ${newest.batteryPercent("finalPercent")}",
        "EM ANDAMENTO".takeIf { newest.optBoolean("active") },
        "%+d p.p.".format(delta),
        "medido ${batteryDuration(sessions.sumOf { it.optLong("durationMs") })}",
        "com interrupções").joinToString(" · ")
    return energyCompose {
        EnergyHistoryRow(if (charge) R.drawable.ic_battery_charging else R.drawable.ic_battery,
            "$label · desde $start", detail) {
            showManagedDialog(themedPopup(this@groupedHistoryRow).setTitle("${sessions.size} registros")
                .setItems(sessions.map {
                    "${formatDate(it.optLong("startedAt"))} · ${it.batteryPercent("initialPercent")} → " +
                        "${it.batteryPercent("finalPercent")} · ${batteryDuration(it.optLong("durationMs"))}"
                }.toTypedArray()) { _, i -> showBatteryAutomaticReport(sessions[i]) }
                .setNegativeButton("Fechar", null).create())
        }
    }
}

private fun MainActivity.showBatteryCompareDialog(sessions: List<JSONObject>) {
    if (sessions.size < 2) return
    val (wrapper, body) = dialogWrapper()
    val captions = sessions.map { item ->
        "${batteryKind(item.optString("kind"))} · ${formatDate(item.optLong("startedAt"))} · ${item.batteryProgress()}"
    }
    lateinit var dialog: android.app.AlertDialog
    body.addView(energyCompose {
        EnergyCompareForm(captions, { dialog.dismiss() }) { a, b ->
            dialog.dismiss()
            showBatteryCompareResult(sessions[a], sessions[b])
        }
    })
    dialog = themedPopup(this).setView(wrapper).create()
    showManagedDialog(dialog)
}

private fun MainActivity.showBatteryCompareResult(first: JSONObject, second: JSONObject) {
    val a = first.batteryHistorySession()
    val b = second.batteryHistorySession()
    val result = BatteryHistoryMath.compare(a, b)
    fun percentage(value: Double) = "%.0f%%".format(Locale.getDefault(), value * 100)
    fun rate(value: Double?) = value?.let { "%+.2f p.p./h".format(Locale.getDefault(), it) } ?: "Indisponível"
    fun temp(item: JSONObject) = item.safeDouble("maxTemperatureC")?.let { "%.1f °C".format(Locale.getDefault(), it) } ?: "Indisponível"
    val rows = mutableListOf(
        EnergyComparisonRow("Variação", first.batteryProgress(), second.batteryProgress()),
        EnergyComparisonRow("Ritmo observado", rate(result.firstRate), rate(result.secondRate)),
        EnergyComparisonRow("Cobertura", percentage(result.firstCoverage), percentage(result.secondCoverage)),
        EnergyComparisonRow("Temperatura máxima", temp(first), temp(second)))
    if (a.kind == "SOLAR" && b.kind == "SOLAR") rows.add(EnergyComparisonRow("Painel nominal",
        a.panelWatts.takeIf { it > 0 }?.let { "$it W" } ?: "?",
        b.panelWatts.takeIf { it > 0 }?.let { "$it W" } ?: "?"))
    val (scroll, body) = dialogWrapper()
    body.addView(energyCompose {
        EnergyComparisonResult("${batteryKind(a.kind)} · ${formatDate(a.startedAt)}",
            "${batteryKind(b.kind)} · ${formatDate(b.startedAt)}", rows,
            if (result.meaningful) rate(result.rateDifference) else null, result.warnings)
    })
    showManagedDialog(themedPopup(this).setView(scroll).setPositiveButton("Fechar", null).create())
}

private fun MainActivity.showBatteryReportDialog(session: JSONObject) {
    val coverage = BatteryHistoryMath.coverage(session.batteryHistorySession().observedMs,
        session.optLong("durationMs"))
    val coverageText = "%.0f%%".format(Locale.getDefault(), coverage * 100)
    val rate = BatteryHistoryMath.rate(session.batteryHistorySession())?.let {
        "%+.2f p.p./h".format(Locale.getDefault(), it)
    }
    val text = batteryReportText(session) + buildString {
        appendLine()
        appendLine("Cobertura confirmada: $coverageText")
        appendLine("Variação observada: ${session.batteryProgress()}")
        if (rate != null) appendLine("Ritmo observado: $rate")
    }
    val (scroll, body) = dialogWrapper()
    batterySessionHeader(body, session, batteryKind(session.optString("kind")))
    body.addView(energyCompose { EnergyReportSummary(energyReportStats(session)) })
    if (session.optString("kind") == "SOLAR") {
        val usb = session.optJSONObject("lastSolarUsb")
        if (usb != null) {
            val power = usb.safeDouble("usbPowerW")
            body.addView(dialogMetricRow("XL4015", power?.let {
                "%.2f W".format(Locale.getDefault(), it)
            } ?: "indisponível"))
            body.addView(dialogMetricRow("IN / OUT", "%.2f V / %.2f V".format(Locale.getDefault(),
                usb.optDouble("panelVoltageV"), usb.optDouble("usbVoltageV"))))
            body.addView(dialogMetricRow("Energia USB", session.safeDouble("solarEstimatedUsbWh")?.let {
                "%.2f Wh".format(Locale.getDefault(), it)
            } ?: "sem duração declarada"))
        }
    }
    showBatteryChartSelector(body, session)
    body.addView(energyCompose { EnergyReportDetails(text) })
    showManagedDialog(themedPopup(this).setTitle("Relatório de bateria").setView(scroll)
        .setNegativeButton("Fechar", null)
        .setNeutralButton("Salvar CSV") { _, _ -> saveBatteryCsv(session) }
        .setPositiveButton("Compartilhar") { _, _ -> shareBatteryReport(text, "Compartilhar relatório") })
}

private fun MainActivity.batteryReportText(item: JSONObject): String = buildString {
    val current = item.currentExtremes()
    appendLine("Tipo: ${batteryKind(item.optString("kind"))}")
    appendLine("Início: ${formatDate(item.optLong("startedAt"))}")
    appendLine("Duração observada: ${batteryDuration(item.optLong("durationMs"))}")
    appendLine("Bateria: ${item.batteryPercent("initialPercent")} → ${item.batteryPercent("finalPercent")}")
    appendLine("Corrente mínima: ${current.minMa?.let { BatteryPresentationMath.signedText(it, 0, "mA") } ?: "indisponível"}")
    appendLine("Corrente máxima: ${current.maxMa?.let { BatteryPresentationMath.signedText(it, 0, "mA") } ?: "indisponível"}")
    appendLine("Corrente média: ${current.meanMa?.let { BatteryPresentationMath.signedText(it, 1, "mA") } ?: "indisponível"}")
    appendLine("Temperatura média/máxima: ${item.safeDouble("meanTemperatureC")?.let { "%.1f °C".format(Locale.getDefault(), it) } ?: "—"} / ${item.safeDouble("maxTemperatureC")?.let { "%.1f °C".format(Locale.getDefault(), it) } ?: "—"}")
    if (item.optString("kind") == "SOLAR") {
        appendLine("Céu informado: ${item.optString("sky")} · painel nominal: ${item.optInt("panelWatts").takeIf { it > 0 }?.let { "$it W" } ?: "não informado"}")
        appendLine("Leituras XL4015: ${item.optInt("solarUsbCount", 0)}")
        appendLine("Energia USB estimada: ${item.safeDouble("solarEstimatedUsbWh")?.let { "%.2f Wh".format(Locale.getDefault(), it) } ?: "sem duração informada"}")
    }
    appendLine("Motivo de término: ${item.optString("stopReason", "em andamento")}")
    append("Medição baseada na bateria do celular; não representa a produção real total do painel.")
}

private fun MainActivity.showBatteryAlertDialog(current: JSONObject) {
    val (wrapper, body) = dialogWrapper()
    val destination = if (batteryRemote) "Aparelho remoto" else "Este aparelho"
    lateinit var dialog: android.app.AlertDialog
    body.addView(energyCompose {
        EnergyAlertForm(destination, current.optInt("goalPercent", 80), current.optInt("lowPercent", 20),
            current.optInt("hotC", 43), { dialog.dismiss() }) { g, l, t ->
            dialog.dismiss()
            queryBatteryReport("alerts", goalPercent = g, lowPercent = l, hotC = t)
        }
    })
    dialog = themedPopup(this).setView(wrapper).create()
    showManagedDialog(dialog)
    dialog.window?.setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
}

private fun MainActivity.automaticSessionDetail(session: JSONObject, allowForecast: Boolean): Pair<String, String?> {
    val kind = session.optString("kind")
    val type = if (kind == "CHARGE") "Carregamento" else "Descarga"
    val observedAt = session.optLong("lastWall")
    val now = System.currentTimeMillis()
    val validForecast = allowForecast && BatteryDashboardPolicy.isRecent(now, observedAt, SESSION_RECENT_MS)
    val minutes = session.optLong("forecastMinutes", -1L)
    val forecast = if (validForecast) BatteryDashboardPolicy.forecastLabel(kind, minutes) else null
    val detail = buildString {
        appendLine("Uai Celular · Sessão automática de $type")
        appendLine("Início: ${formatDate(session.optLong("startedAt"))}")
        appendLine("Bateria: ${session.batteryPercent("initialPercent")} → ${session.batteryPercent("finalPercent")}")
        appendLine("Duração: ${batteryDuration(session.optLong("durationMs"))}")
        appendLine("Tempo com leituras consecutivas válidas: ${batteryDuration(session.optLong("observedMs"))}")
        appendLine("Cobertura das medições: ${session.safeDouble("coveragePercent")?.let { "%.0f%%".format(Locale.getDefault(), it) } ?: "indisponível"}")
        appendLine("Corrente média líquida: ${BatteryPresentationMath.currentText(session.safeDouble("meanCurrentMa"), kind = kind)}")
        appendLine("Fonte Android: ${session.optString("powerSource", "").takeUnless { it.isBlank() || it == "null" } ?: "não identificada"}")
        appendLine("Temperatura máxima observada: ${session.safeDouble("maxTemperatureC")?.let { "%.1f °C".format(Locale.getDefault(), it) } ?: "indisponível"}")
        appendLine("Término: ${session.optString("stopReason").ifBlank {
            if (session.optBoolean("active")) "Em andamento" else "Concluída"
        }}")
        if (forecast != null) {
            appendLine("Previsão: $forecast")
            if (minutes > 0) appendLine("Horário aproximado: ${formatDate(observedAt + minutes * 60_000L)}")
            if (kind == "CHARGE") {
                listOf(80 to "forecast80Minutes", 90 to "forecast90Minutes").forEach { (goal, key) ->
                    val remaining = session.optLong(key, -1L)
                    if (remaining >= 0) appendLine("Até $goal%: " + if (remaining == 0L) "alcançado"
                        else "≈ ${BatteryDashboardPolicy.minutesLabel(remaining)}")
                }
            }
            session.safeDouble("forecastRatePercentHour")?.let { rate ->
                appendLine("Ritmo usado na previsão: ${"%.1f p.p./h".format(Locale.getDefault(), rate)}")
            }
            session.optString("forecastBasis").takeIf { it.isNotBlank() }?.let { appendLine("Base da estimativa: $it") }
        }
        append("Previsões são estimativas baseadas na variação do percentual, não medições de capacidade.")
    }
    return detail to forecast
}

private fun MainActivity.showBatteryAutomaticReport(session: JSONObject, allowForecast: Boolean = false) {
    val type = if (session.optString("kind") == "CHARGE") "Carregamento" else "Descarga"
    val (detail, forecast) = automaticSessionDetail(session, allowForecast)
    val (wrapper, body) = dialogWrapper()
    batterySessionHeader(body, session, type, forecast)
    showBatteryChartSelector(body, session)
    body.addView(energyCompose { EnergyReportDetails(detail) })
    showManagedDialog(themedPopup(this).setTitle("Sessão automática").setView(wrapper)
        .setNegativeButton("Fechar", null)
        .setPositiveButton("Compartilhar") { _, _ -> shareBatteryReport(detail, "Compartilhar sessão") })
}

private fun MainActivity.energySession(session: JSONObject, type: String, forecast: String? = null): EnergySessionSummary =
    EnergySessionSummary(type, session.optLong("startedAt", 0L).takeIf { it > 0 }?.let { formatDate(it) },
        session.optBoolean("active"), session.batteryPercent("initialPercent"), session.batteryPercent("finalPercent"),
        batteryDuration(session.optLong("durationMs")), session.batteryProgress(), forecast)

private fun MainActivity.batterySessionHeader(body: LinearLayout, session: JSONObject, type: String,
    forecast: String? = null) {
    val summary = energySession(session, type, forecast)
    body.addView(energyCompose { EnergySessionHero(summary) })
}

private fun MainActivity.showBatteryChartSelector(body: LinearLayout, session: JSONObject) {
    val points = session.optJSONArray("points")
    body.addView(energyCompose {
        EnergySessionChart(hasSamples = points != null && points.length() >= 2) { metric, title, ink, accent ->
            BatteryLabChart(this@showBatteryChartSelector, requireNotNull(points), metric, ink, accent,
                session.optLong("startedAt", 0L)).apply { contentDescription = "$title ao longo da sessão" }
        }
    })
}

private fun MainActivity.shareBatteryReport(text: String, title: String) {
    startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
        this.type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }, title))
}

/** Gráfico com eixos, faixas e lacunas: nunca conecta amostras com diferença >90s. */
private class BatteryLabChart(context: Context, private val samples: JSONArray, private val metric: String,
    ink: Int, accent: Int, private val sessionStartMs: Long) : View(context) {
    private val density = resources.displayMetrics.density
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = accent; style = Paint.Style.STROKE; strokeWidth = 2.5f * density; strokeCap = Paint.Cap.ROUND
    }
    private val mark = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent; style = Paint.Style.FILL }
    private val grid = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = ink; alpha = 46; strokeWidth = 1f * density }
    private val zeroGrid = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ink; alpha = 200; strokeWidth = 1.5f * density
        pathEffect = android.graphics.DashPathEffect(floatArrayOf(6f * density, 4f * density), 0f)
    }
    private val axisText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ink; alpha = 230
        textSize = android.util.TypedValue.applyDimension(android.util.TypedValue.COMPLEX_UNIT_SP,
            12f, resources.displayMetrics)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val right = width.toFloat() - 8f * density
        val top = 5f * density + axisText.textSize / 2
        val timeBaseline = height - 3f * density - axisText.descent()
        val bottom = timeBaseline - axisText.textSize - 3f * density
        if (right <= 0 || bottom <= top) return
        val entries = (0 until samples.length()).mapNotNull { samples.optJSONObject(it) }
            .map { sample ->
                val value = when (metric) {
                    "percent" -> sample.optInt("percent", -1).takeIf { it in 0..100 }?.toDouble()
                    "ma" -> (sample.safeDouble("ma") ?: sample.safeDouble("currentMa"))?.takeIf { it in -30_000.0..30_000.0 }
                    "temp" -> (sample.safeDouble("temp") ?: sample.safeDouble("temperatureC"))?.takeIf { it in -30.0..100.0 }
                    else -> null
                }
                sample to value
            }
        val valid = entries.filter { it.second != null && it.first.optLong("wall", 0L) > 0L }
        if (valid.size < 2) {
            drawInsufficient(canvas, (bottom + top) / 2f)
            return
        }
        val minT = valid.minOf { it.first.optLong("wall") }
        val maxT = valid.maxOf { it.first.optLong("wall") }
        if (maxT <= minT) {
            drawInsufficient(canvas, (bottom + top) / 2f)
            return
        }
        val values = valid.mapNotNull { it.second }
        val minimum = values.minOrNull() ?: return
        val maximum = values.maxOrNull() ?: return
        val pad = (maximum - minimum).coerceAtLeast(1.0) * 0.12
        val (low, high) = EnergyChartPolicy.bounds(metric, minimum, maximum, pad)
        val span = high - low
        val locale = Locale.getDefault()
        val ticks = EnergyChartPolicy.tickRatios(metric, low, high).mapNotNull { ratio ->
            BatteryDashboardPolicy.axisLabel(metric, low + ratio * span, locale)?.let { ratio to it }
        }.distinctBy { it.second }
        val left = (ticks.maxOfOrNull { axisText.measureText(it.second) } ?: 0f) + 12f * density
        if (right <= left) return
        ticks.forEach { (ratio, tick) ->
            val y = bottom - ratio * (bottom - top)
            val linePaint = if (EnergyChartPolicy.isZeroReference(metric, low, high, ratio)) zeroGrid else grid
            canvas.drawLine(left, y, right, y, linePaint)
            canvas.drawText(tick, 2f * density, y - (axisText.ascent() + axisText.descent()) / 2, axisText)
        }
        val origin = sessionStartMs.takeIf { it in 1..minT } ?: minT
        val firstTime = batteryDuration(minT - origin)
        val lastTime = batteryDuration(maxT - origin)
        val endX = right - axisText.measureText(lastTime)
        canvas.drawText(firstTime, left, timeBaseline, axisText)
        if (lastTime != firstTime && endX >= left + axisText.measureText(firstTime) + 6f * density)
            canvas.drawText(lastTime, endX, timeBaseline, axisText)
        fun x(t: Long): Float = left + (t - minT).toFloat() / (maxT - minT) * (right - left)
        fun y(v: Double): Float = bottom - ((v - low) / span).toFloat() * (bottom - top)
        var previous: Pair<JSONObject, Double>? = null
        entries.forEach { (item, value) ->
            if (value == null || item.optLong("wall", 0L) <= 0L) {
                previous = null // Não conecta sobre amostra inválida.
                return@forEach
            }
            val prior = previous
            val t = item.optLong("wall")
            if (prior != null) {
                val deltaWall = t - prior.first.optLong("wall")
                val deltaElapsed = item.optLong("elapsed", -1L) - prior.first.optLong("elapsed", -1L)
                if (deltaWall in 1..90_000L && deltaElapsed in 1..90_000L &&
                    kotlin.math.abs(deltaElapsed - deltaWall) <= 10_000L) {
                    canvas.drawLine(x(prior.first.optLong("wall")), y(prior.second), x(t), y(value), stroke)
                }
            }
            canvas.drawCircle(x(t), y(value), 1.65f * density, mark)
            previous = item to value
        }
    }
    private fun drawInsufficient(canvas: Canvas, y: Float) {
        val text = "Poucas amostras"
        canvas.drawText(text, ((width - axisText.measureText(text)) / 2).coerceAtLeast(0f), y, axisText)
    }
}
