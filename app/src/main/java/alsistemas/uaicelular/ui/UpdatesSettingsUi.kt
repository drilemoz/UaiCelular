package alsistemas.uaicelular.ui

import android.widget.LinearLayout
import alsistemas.uaicelular.R
import alsistemas.uaicelular.core.RecentDevices
import alsistemas.uaicelular.core.SettingsStore
import alsistemas.uaicelular.transport.RemoteClient
import org.json.JSONObject
import alsistemas.uaicelular.updates.UpdateCheckTrigger
import alsistemas.uaicelular.updates.UpdateController
import alsistemas.uaicelular.updates.UpdatePreferences
import alsistemas.uaicelular.updates.UpdateScheduler
import java.text.DateFormat
import java.util.Date
import kotlin.concurrent.thread

private data class LocalUpdateSnapshot(
    val status: String, val checkedAt: Long, val availableVersion: String, val progress: String?,
    val stateCode: String, val downloadId: Long
)

/** Ajustes locais e pedidos remotos autorizados; nenhum comando remoto inicia instalação. */
internal fun MainActivity.fillUpdatesSettings(layout: LinearLayout) {
    fun snapshot() = LocalUpdateSnapshot(
        UpdateController.state(this), UpdateController.lastCheck(this), UpdateController.availableVersion(this),
        UpdateController.downloadProgress(this), UpdatePreferences.getString(this, "state_code"),
        UpdatePreferences.getLong(this, "download_id")
    )
    val shown = snapshot()
    val last = shown.checkedAt
    val lastText = if (last > 0) DateFormat.getDateTimeInstance().format(Date(last)) else "Nunca"
    val version = shown.availableVersion
    val localCode = shown.stateCode
    val origin = if (UpdateController.prepared(this)) {
        if (android.os.Build.VERSION.SDK_INT < 26 || packageManager.canRequestPackageInstalls())
            "Autorizada; Android ainda pedirá confirmação" else "Requer autorização local no Android"
    } else null
    layout.addView(energyCompose {
        LocalUpdateOverview(alsistemas.uaicelular.transport.AppVersion.NAME, shown.status,
            lastText, version, shown.progress, origin, localCode in setOf("error", "cancelled"))
    })
    sectionGap(layout, 8)
    if (UpdatePreferences.getLong(this, "download_id") > 0L && !UpdateController.prepared(this)) {
        localUpdateActionPair(layout, "Atualizar estado", {
            thread(name = "UaiCelular-update-reconcile") {
                val outcome = UpdateController.reconcilePending(applicationContext)
                runOnUiThread { if (!isFinishing && !isDestroyed) {
                    if (mode == 3 && settingsSection == "updates") openSettingsSection("updates")
                    message(outcome)
                } }
            }
        }, "Cancelar download", {
            showAppConfirm("Cancelar download deste aparelho?",
                "Cancela somente a transferência atual; o aplicativo instalado não é alterado.",
                R.drawable.ic_shield, "Cancelar download") {
                thread(name = "UaiCelular-update-cancel") {
                    val outcome = UpdateController.cancelDownload(applicationContext)
                    runOnUiThread { if (!isFinishing && !isDestroyed) {
                        if (mode == 3 && settingsSection == "updates") openSettingsSection("updates")
                        message(outcome.second)
                    } }
                }
            }
        })
    }
    sectionGap(layout, 8)
    fun verifyNow() {
        if (localUpdateCheckBusy) return
        localUpdateCheckBusy = true
        message("Consultando as Releases do GitHub…")
        thread(name = "UaiCelular-update-manual") {
            try {
                val result = UpdateController.check(applicationContext, UpdateCheckTrigger.LOCAL_MANUAL)
                runOnUiThread {
                    if (active && !isFinishing && !isDestroyed && mode == 3 && settingsSection == "updates")
                        message(result)
                }
            } finally {
                runOnUiThread { localUpdateCheckBusy = false }
            }
        }
    }
    // Atualiza status, progresso e a ação Instalar enquanto a página fica visível.
    // Cada renderização descarta o observador da View anterior.
    val observeLocalUpdate = object : Runnable {
        override fun run() {
            if (!active || isFinishing || isDestroyed || mode != 3 ||
                settingsSection != "updates" || !layout.isAttachedToWindow) return
            if (snapshot() != shown) {
                val scroll = content.parent as? android.widget.ScrollView
                val y = scroll?.scrollY ?: 0
                render()
                scroll?.post { scroll.scrollTo(0, y) }
            } else {
                handler.postDelayed(this, 2_000L)
            }
        }
    }
    handler.postDelayed(observeLocalUpdate, 2_000L)
    if (UpdateController.prepared(this)) {
        val downloadedCode = UpdatePreferences.getLong(this, "download_code")
        val availableCode = UpdatePreferences.getString(this, "available_code").toLongOrNull() ?: 0L
        if (availableCode > downloadedCode) {
            layout.addView(energyCompose { LocalUpdateButton("Baixar versão mais recente", false) {
                showAppConfirm("Substituir APK preparado por versão mais recente?",
                    "O arquivo anterior será substituído após iniciar o novo download; a versão instalada não muda.",
                    R.drawable.ic_folder_download, "Baixar nova versão") {
                    thread(name = "UaiCelular-update-newer") {
                        val outcome = UpdateController.download(applicationContext)
                        runOnUiThread { if (!isFinishing && !isDestroyed) {
                            if (mode == 3 && settingsSection == "updates") openSettingsSection("updates")
                            message(outcome)
                        } }
                    }
                }
            } })
        }
        localUpdateActionPair(layout, "Verificar agora", { verifyNow() }, "Instalar APK", {
            confirmLocalUpdateInstall()
        }, emphasizeFirst = true)
    } else if (version.isNotBlank() &&
        (UpdatePreferences.getString(this, "available_code").toIntOrNull() ?: 0) >
        alsistemas.uaicelular.BuildConfig.VERSION_CODE &&
        UpdatePreferences.getLong(this, "download_id") == 0L) {
        localUpdateActionPair(layout, "Verificar agora", { verifyNow() }, "Baixar APK", {
            thread(name = "UaiCelular-update-download") {
                val outcome = UpdateController.download(applicationContext)
                runOnUiThread { if (!isFinishing && !isDestroyed) {
                    if (mode == 3 && settingsSection == "updates") openSettingsSection("updates")
                    message(outcome)
                } }
            }
        }, emphasizeFirst = true)
    } else {
        layout.addView(energyCompose { LocalUpdateButton("Verificar agora", true) { verifyNow() } })
    }
    sectionGap(layout, 9)
    val preferences = listOf(
        LocalUpdateOption("checking", "Verificação automática", "Ao abrir, a cada 2 minutos em uso e também em segundo plano", UpdatePreferences.checking(this)),
        LocalUpdateOption("auto_download", "Download automático", "Baixa quando uma consulta encontra versão compatível. Você confirma a instalação.", UpdatePreferences.autoDownload(this)),
        LocalUpdateOption("unmetered", "Somente Wi-Fi não tarifado", "Não usar dados móveis", UpdatePreferences.unmetered(this)),
        LocalUpdateOption("battery_care", "Economia de bateria", "Adiar em bateria baixa ou durante testes", UpdatePreferences.batteryCare(this))
    )
    val minutes = UpdatePreferences.intervalMinutes(this)
    val choices = listOf(30, 60, 180, 360, 720, 1440)
    layout.addView(energyCompose {
        LocalUpdatePreferences(preferences, UpdateIntervalLabel.format(minutes), onToggle = { option ->
            UpdatePreferences.update(this, option.key, !option.enabled)
            UpdateScheduler.refresh(this)
            if (option.key == "checking" && !option.enabled) UpdateController.checkOnForeground(this)
            openSettingsSection("updates")
        }, onInterval = {
            showLocalUpdateIntervalDialog(
                choices.map { UpdateIntervalLabel.format(it) to
                    (if (it == 60) "Padrão recomendado" else "Intervalo aproximado") },
                choices.indexOf(minutes)) { which ->
                UpdatePreferences.interval(this, choices[which])
                UpdateScheduler.refresh(this)
                openSettingsSection("updates")
            }
        })
    })
    sectionGap(layout, 11)
    layout.addView(settingsDetailSubheading("Aparelhos pareados"))
    val requests = UpdatePreferences.remoteRequests(this)
    layout.addView(settingsDetailToggle(R.drawable.ic_shield, "Aceitar pedidos remotos",
        "Permite consultar e baixar; nunca instalar remotamente", requests) {
        UpdatePreferences.update(this, "remote_requests", !requests)
        UpdateScheduler.refresh(this)
        openSettingsSection("updates")
    })
    sectionGap(layout, 8)
    val host = SettingsStore.getRemoteHost(this)
    val key = if (host.isNotBlank()) RecentDevices.key(this, host) else null
    if (key == null) {
        layout.addView(settingsDetailNote("Selecione e pareie outro aparelho para consultar e solicitar a atualização dele."))
    } else {
        layout.addView(settingsDetailMetric("Aparelho selecionado", host))
        val selectedAtLastCheck = UpdatePreferences.getString(this, "last_remote_host") == host
        val remoteState = if (selectedAtLastCheck) UpdatePreferences.getString(this, "last_remote_state") else ""
        val remoteProgress = if (selectedAtLastCheck) UpdatePreferences.getString(this, "last_remote_progress") else ""
        val remoteVersion = if (selectedAtLastCheck) UpdatePreferences.getString(this, "last_remote_version") else ""
        val remoteChecked = if (selectedAtLastCheck) UpdatePreferences.getLong(this, "last_remote_checked") else 0L
        if (remoteChecked > 0) layout.addView(settingsDetailMetric("Última resposta do monitorado",
            DateFormat.getDateTimeInstance().format(Date(remoteChecked))))
        if (remoteVersion.isNotBlank()) layout.addView(settingsDetailMetric("Versão remota consultada", remoteVersion))
        if (remoteState.isNotBlank()) layout.addView(settingsDetailMetric("Atualizador remoto", remoteState))
        if (remoteProgress.isNotBlank()) layout.addView(settingsDetailMetric("Transferência remota", remoteProgress))
        sectionGap(layout, 6)
        settingsDetailActionPair(layout, "Consultar remoto", { requestRemoteAppUpdate("status") },
            "Verificar e baixar", {
                showAppConfirm("Solicitar atualização no remoto?",
                    "O aparelho pareado verificará as Releases e tentará baixar um APK " +
                        "respeitando rede e bateria. A instalação permanece local.",
                    R.drawable.ic_shield, "Solicitar") {
                    requestRemoteAppUpdate("checkDownload")
                }
            })
        sectionGap(layout, 5)
        val remoteCode = if (selectedAtLastCheck) UpdatePreferences.getString(this, "last_remote_state_code") else ""
        val remotePercent = if (selectedAtLastCheck) UpdatePreferences.getString(this, "last_remote_percent").toIntOrNull() else null
        if (remotePercent != null && remotePercent in 0..100 && remoteCode in setOf("downloading", "queued"))
            layout.addView(settingsDetailMetric("Progresso do monitorado", "$remotePercent%"))
        val installedPermission = if (selectedAtLastCheck) UpdatePreferences.getString(this, "last_remote_install_permission") else ""
        val remoteReady = remoteCode == "ready"
        if (remoteReady) layout.addView(settingsDetailMetric("Instalação no monitorado",
            if (installedPermission == "true") "APK pronto; confirme no outro celular" else "Libere a origem no outro celular e confirme"))
        if (remoteCode.isNotBlank()) layout.addView(settingsDetailMetric("Etapa remota", remoteCode))
        val remoteAllowed = if (selectedAtLastCheck) UpdatePreferences.getString(this, "last_remote_allowed") else ""
        if (remoteAllowed == "false") layout.addView(settingsDetailNote(
            "O monitorado não autorizou pedidos de atualização. Ative a autorização nele para baixar remotamente."))
        sectionGap(layout, 6)
        layout.addView(settingsDetailButton("Acompanhar remoto por 3 minutos") {
            beginRemoteUpdatePolling()
            requestRemoteAppUpdate("status")
        })
        val remotePending = if (selectedAtLastCheck)
            UpdatePreferences.getString(this, "last_remote_pending") == "true" else false
        if (remotePending) {
            sectionGap(layout, 5)
            settingsDetailActionPair(layout, "Atualizar progresso", {
                requestRemoteAppUpdate("status")
            }, "Cancelar remoto", {
                showAppConfirm("Cancelar download no aparelho monitorado?",
                    "Cancela somente a transferência pendente. Não altera o APK instalado nem as permissões.",
                    R.drawable.ic_shield, "Cancelar download") {
                    requestRemoteAppUpdate("cancel")
                }
            })
        } else if (remoteCode in setOf("available", "error", "cancelled", "waiting")) {
            sectionGap(layout, 5)
            layout.addView(settingsDetailButton("Tentar download remoto") { requestRemoteAppUpdate("download") })
        }
        sectionGap(layout, 5)
        layout.addView(settingsDetailNote("O acompanhamento consulta o aparelho a cada 15 s somente com esta tela aberta, por até 3 minutos. " +
            "Com a tela apagada ou sem rede, as consultas param. A instalação nunca é remota."))
    }
    sectionGap(layout, 12)
    layout.addView(settingsDetailNote("A instalação exige confirmação local. São aceitas apenas Releases verificadas e assinadas. Consultas periódicas podem atrasar no Android."))
}

/** Comando cifrado para um único par autenticado; retorno assíncrono com checagem de identidade. */
internal fun MainActivity.requestRemoteAppUpdate(action: String, silent: Boolean = false) {
    if (updatePollingBusy) return
    val targetHost = SettingsStore.getRemoteHost(this)
    val expectedKey = if (targetHost.isNotBlank()) RecentDevices.key(this, targetHost)?.copyOf() else null
    if (expectedKey == null) { if (!silent) message("Selecione e pareie o aparelho remoto."); return }
    val accessMethod = remoteConnection.method
    updatePollingBusy = true
    if (!silent) message("Solicitando $action ao aparelho pareado…")
    thread(name = "UaiCelular-update-remote") {
        val result = runCatching {
            RemoteClient.appUpdate(targetHost, expectedKey, applicationContext, accessMethod, action)
        }
        val unchanged = SettingsStore.getRemoteHost(applicationContext) == targetHost &&
            RecentDevices.key(applicationContext, targetHost)?.contentEquals(expectedKey) == true
        if (unchanged && result.isSuccess) {
            val reply = result.getOrThrow()
            val data = reply.optJSONObject("data") ?: JSONObject()
            UpdatePreferences.putLong(applicationContext, "last_remote_checked", System.currentTimeMillis())
            UpdatePreferences.putString(applicationContext, "last_remote_host", targetHost)
            UpdatePreferences.putString(applicationContext, "last_remote_version", data.optString("version").take(50))
            UpdatePreferences.putString(applicationContext, "last_remote_state", data.optString("state").take(160))
            UpdatePreferences.putString(applicationContext, "last_remote_progress", data.optString("progress").take(80))
            UpdatePreferences.putString(applicationContext, "last_remote_state_code", data.optString("stateCode").take(32))
            UpdatePreferences.putString(applicationContext, "last_remote_percent", data.optInt("progressPercent", -1).toString())
            UpdatePreferences.putString(applicationContext, "last_remote_install_permission", data.optBoolean("installOriginAllowed", false).toString())
            UpdatePreferences.putString(applicationContext, "last_remote_allowed", data.optBoolean("remoteAllowed", false).toString())
            UpdatePreferences.putString(applicationContext, "last_remote_pending", data.optBoolean("transferPending", false).toString())
        }
        runOnUiThread {
            updatePollingBusy = false
            if (!isFinishing && !isDestroyed && unchanged && active && mode == 3 && settingsSection == "updates") {
                val scroll = content.parent as? android.widget.ScrollView
                val y = scroll?.scrollY ?: 0
                render()
                scroll?.post { scroll.scrollTo(0, y) }
                if (!silent) {
                    val reply = result.getOrNull()
                    message(if (reply != null) reply.optString("message", "Solicitação recebida")
                        else (result.exceptionOrNull()?.message ?: "Falha ao consultar o aparelho remoto"))
                    if (action == "checkDownload" && reply?.optBoolean("ok") == true) beginRemoteUpdatePolling()
                }
            }
        }
    }
}

/** Polling limitado à tela visível. Nunca cria serviço ou temporizador de fundo. */
internal fun MainActivity.beginRemoteUpdatePolling() {
    updatePollingUntilMs = android.os.SystemClock.elapsedRealtime() + 3 * 60_000L
    handler.removeCallbacks(remoteUpdateStatusPoller)
    if (active && mode == 3 && settingsSection == "updates")
        handler.postDelayed(remoteUpdateStatusPoller, 15_000L)
}

internal fun MainActivity.pollRemoteUpdateOnce() {
    if (!active || mode != 3 || settingsSection != "updates" ||
        android.os.SystemClock.elapsedRealtime() >= updatePollingUntilMs) return
    if (!updatePollingBusy) requestRemoteAppUpdate("status", silent = true)
    handler.postDelayed(remoteUpdateStatusPoller, 15_000L)
}

internal fun MainActivity.confirmLocalUpdateInstall() {
    showAppConfirm("Instalar atualização do Uai Celular?",
        "O Android pedirá sua confirmação. A instalação pode reiniciar o app e interromper uma medição ou conexão ativa.",
        R.drawable.ic_shield, "Abrir instalador") {
        message(UpdateController.installFromUserTap(this))
    }
}
