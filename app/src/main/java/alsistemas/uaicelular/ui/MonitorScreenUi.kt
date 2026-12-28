package alsistemas.uaicelular.ui

import android.content.Intent
import alsistemas.uaicelular.core.SettingsStore
import alsistemas.uaicelular.service.MonitorService
import alsistemas.uaicelular.capture.ScreenFrameStore
import alsistemas.uaicelular.capture.ScreenShareService
import android.media.projection.MediaProjectionManager
import alsistemas.uaicelular.transport.AuthenticatedAccess

/** Alpha.22: módulo de interface extraído de MainActivity. Sem estado de conexão próprio. */

/** Tela monitorada: estado, permissões, compartilhamento e acessos. */
internal fun MainActivity.renderMonitor() {
    val enabled = SettingsStore.isMonitorEnabled(this)
    val running = MonitorService.isRunning
    val status = MonitorLocalStatus.from(enabled, running, MonitorService.isServiceActive)
    val address = preferredLocalAddress() ?: "IP indisponível"
    content.addView(energyCompose { MonitorLocalStatusContent(status, address) })
    gap(12)
    val actionTiles = mutableListOf<MonitorLocalAction>()
    fun addCompact(title: String, icon: Int, emphasize: Boolean = false, onClick: () -> Unit) {
        actionTiles.add(MonitorLocalAction(icon, title, emphasize, title == "Interromper", onClick))
    }
    if (enabled && running) {
        addCompact("Gerar QR", alsistemas.uaicelular.R.drawable.ic_qr, true) { chooseQrAddress() }
        addCompact("Mostrar info", alsistemas.uaicelular.R.drawable.ic_info) { showMyConnectionInfo() }
        addCompact("Interromper", alsistemas.uaicelular.R.drawable.ic_power) {
            SettingsStore.setMonitorEnabled(this, false)
            ScreenShareService.stop(this)
            MonitorService.refreshModes(this)
            render()
        }
    } else {
        addCompact(if (enabled) "Retomar" else "Ativar", alsistemas.uaicelular.R.drawable.ic_power, true) {
            if (enabled) startServiceExplicitly() else requestStart()
        }
        addCompact("Mostrar info", alsistemas.uaicelular.R.drawable.ic_info) { showMyConnectionInfo() }
        addCompact("Ativar + Foto", alsistemas.uaicelular.R.drawable.ic_remote_camera) {
            startActivity(Intent(this, RemotePhotoSetupActivity::class.java))
        }
    }
    content.addView(energyCompose { MonitorLocalActionsContent(actionTiles) })
    gap(16)
    val localState = alsistemas.uaicelular.core.DeviceStateReader.snapshot(this)
    val hasUsage = localState.optBoolean("usagePermission")
    val hasWifi = checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED
    // Permissões e preparação: apresentação do estado observado e mesmos destinos locais.
    content.addView(energyCompose {
        MonitorPreparationContent(
            screenState = localState.optString("screenState"),
            hasUsage = hasUsage, hasLocation = hasWifi,
            onDiagnostics = { openSettingsModule(); openSettingsSection("diagnostics") },
            onPreparation = { openSettingsModule(); openSettingsSection("preparation") }
        )
    })
    if (enabled && running) {
        gap(11)
        val cameraRunning = alsistemas.uaicelular.capture.CameraFrameStore.isActive()
        val photoArmed = alsistemas.uaicelular.service.PhotoReadyService.armed
        val captures = listOf(
            MonitorSharingItem(alsistemas.uaicelular.R.drawable.ic_monitor,
                "Tela", if (ScreenFrameStore.sharing) "Em transmissão" else "Exige autorização por sessão",
                selected = ScreenFrameStore.sharing) {
                if (ScreenFrameStore.sharing) {
                    ScreenShareService.stop(this)
                    handler.postDelayed({ if (active && mode == 0) render() }, 300L)
                } else {
                    showAppConfirm("Compartilhar a tela?",
                        "O aparelho controlador pareado poderá ver o que aparecer nesta tela, inclusive informações privadas. " +
                        "O Android solicitará sua autorização para a sessão. Sem gravação. Toque e áudio só funcionam se habilitados separadamente em Configurações. A sessão permanece ativa durante desconexões até você parar ou o Android encerrar.",
                        confirmText = "Autorizar captura") {
                        val manager = getSystemService(MediaProjectionManager::class.java)
                        startActivityForResult(manager.createScreenCaptureIntent(), screenCaptureRequest)
                    }
                }
            },
            MonitorSharingItem(alsistemas.uaicelular.R.drawable.ic_remote_camera,
                "Câmera", if (cameraRunning) "Ativa" else "Prévia iniciada localmente",
                selected = cameraRunning) {
                showAppConfirm("Compartilhar câmera ao vivo?",
                    "A câmera ficará aberta somente enquanto a tela de câmera estiver visível neste telefone. Um controlador pareado poderá ver quadros JPEG da câmera frontal ou traseira. Não há áudio ou gravação no monitorado. Voltar ou bloquear a tela interrompe a captura.",
                    confirmText = "Abrir câmera") {
                    startActivity(Intent(this, CameraShareActivity::class.java))
                }
            },
            MonitorSharingItem(alsistemas.uaicelular.R.drawable.ic_remote_camera,
                "Foto", if (photoArmed) "Fotografia preparada" else "Armar com consentimento local",
                selected = photoArmed) {
                startActivity(Intent(this, RemotePhotoSetupActivity::class.java))
            }
        )
        content.addView(energyCompose { MonitorSharingContent(captures) })
    }
    gap(16)
    if (enabled && running) renderIncomingAccess()
    else content.addView(energyCompose { MonitorPrivacyNotice("Aguardando ativação local") })
    gap(10)
    content.addView(energyCompose { MonitorPrivacyNotice("Permissões e privacidade podem ser revisadas em Ajustes.") })
}

/** Event-driven on authenticated requests, plus timeout refresh for disconnected clients. */
private fun MainActivity.renderIncomingAccess() {
    val peers = AuthenticatedAccess.recent()
    val rows = peers.map { peer ->
        MonitorAccessRow(peer.name, peer.address, peer.method) { showIncomingAccessActions(peer) }
    }
    content.addView(energyCompose { MonitorAccessContent(rows, AuthenticatedAccess.STALE_AFTER_MS / 1000L) })
}

private fun MainActivity.showIncomingAccessActions(peer: AuthenticatedAccess.Peer) {
    // O cartão pode permanecer na tela sem redesenhar a cada consulta. Buscar a
    // atividade mais recente somente no momento em que o usuário abre os detalhes.
    val observed = AuthenticatedAccess.recent().firstOrNull { it.key == peer.key }
    val latest = observed ?: peer
    val (wrapper, layout) = dialogWrapper()
    val fields = listOf(
        "Nome informado" to latest.name.ifBlank { "Não informado" },
        "IP de origem" to latest.address,
        "Método informado" to latest.method,
        "Último acesso" to formatDate(latest.lastSeenMs),
        "Primeiro acesso" to formatDate(latest.sinceMs)
    )
    layout.addView(energyCompose { MonitorAccessDetailContent(fields, stillRecent = observed != null) })
    val dialog = themedPopup(this)
        .setTitle("Acesso autenticado")
        .setView(wrapper)
        .setNeutralButton("Trocar chave") { _, _ -> confirmRotateMonitorKey() }
        .setNegativeButton("Fechar", null)
        .setPositiveButton("Parar serviço") { _, _ ->
            showAppConfirm(
                "Interromper monitoramento?",
                "Todos os aparelhos pareados perderão acesso aos dados enquanto o serviço estiver parado.",
                alsistemas.uaicelular.R.drawable.ic_power, "Interromper"
            ) {
                SettingsStore.setMonitorEnabled(this, false)
                ScreenShareService.stop(this)
                        MonitorService.refreshModes(this)
                render()
            }
        }.create()
    showManagedDialog(dialog)
}

