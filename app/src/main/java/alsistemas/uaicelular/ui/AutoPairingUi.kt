package alsistemas.uaicelular.ui

import android.app.AlertDialog
import alsistemas.uaicelular.R
import alsistemas.uaicelular.core.RecentDevices
import alsistemas.uaicelular.core.SettingsStore
import alsistemas.uaicelular.service.AutoPairNotice
import alsistemas.uaicelular.transport.AutoPairing
import kotlin.concurrent.thread

private var shownRequest: AutoPairing.Request? = null
private var requestDialog: AlertDialog? = null
private var scanning = false

internal fun MainActivity.watchAutoPairing() {
    AutoPairing.listener = { runOnUiThread { showPendingAutoPair() } }
    handler.post { showPendingAutoPair() }
}

/** Monitorado: sai do QR, vai para a aba Monitorado e pede aceite. Fechar sem escolher não aceita. */
internal fun MainActivity.showPendingAutoPair() {
    val request = AutoPairing.pending?.takeIf { it.open }
    if (request == null) {
        requestDialog?.dismiss(); requestDialog = null; shownRequest = null
        return
    }
    if (!active || (request === shownRequest && requestDialog?.isShowing == true)) return
    activeUiDialog?.dismiss()
    navigateMainTab(0)
    shownRequest = request
    val dialog = themedPopup(this)
        .setTitle("Permitir este aparelho?")
        .setMessage("${request.name} (${request.address}) quer acessar este celular.\n\n" +
            "Código: ${request.code}\n\nAceite somente se o mesmo código aparecer no outro aparelho.")
        .setNegativeButton("Recusar") { _, _ -> request.decide(false) }
        .setPositiveButton("Aceitar") { _, _ ->
            request.decide(true)
            getSystemService(android.app.NotificationManager::class.java)?.cancel(AutoPairNotice.ID)
        }.create()
    dialog.setOnDismissListener { handler.postDelayed({
        // Tocar fora apenas fecha o aviso; o pedido expira sozinho.
        if (requestDialog === dialog) requestDialog = null
    }, 100L) }
    requestDialog = dialog
    showManagedDialog(dialog)
}

/** Controlador: procura aparelhos com o Monitorado ativo na mesma rede. */
internal fun MainActivity.startAutoScan() {
    if (scanning) return
    scanning = true
    val progress = themedPopup(this).setTitle("Procurando aparelhos")
        .setMessage("Verificando a rede local. Deixe o Monitorado ativo no outro celular.")
        .setNegativeButton("Cancelar", null).create()
    showManagedDialog(progress)
    thread(name = "UaiCelular-scan") {
        val found = runCatching { AutoPairing.scan() }.getOrDefault(emptyList())
        runOnUiThread {
            scanning = false
            if (!progress.isShowing || isFinishing || isDestroyed) return@runOnUiThread
            progress.dismiss()
            if (found.isEmpty()) showAppNotice("Nenhum aparelho encontrado",
                "Confira se os dois estão no mesmo Wi-Fi, com a mesma versão e com o Monitorado ativo.",
                R.drawable.ic_wifi)
            else showManagedDialog(themedPopup(this).setTitle("Aparelhos encontrados")
                .setItems(found.map { "${it.name} · ${it.host}" }.toTypedArray()) { _, i -> requestAutoPair(found[i]) }
                .setNegativeButton("Fechar", null).create())
        }
    }
}

private fun MainActivity.requestAutoPair(device: AutoPairing.Found) {
    val waiting = themedPopup(this).setTitle("Aguardando ${device.name}")
        .setMessage("Conectando…").setNegativeButton("Cancelar", null).create()
    showManagedDialog(waiting)
    val ownName = android.os.Build.MANUFACTURER + " " + android.os.Build.MODEL
    thread(name = "UaiCelular-auto-pair") {
        val result = runCatching {
            AutoPairing.request(device.host, ownName) { code ->
                runOnUiThread { waiting.setMessage(
                    "Aceite no outro aparelho.\n\nCódigo: $code\n\nOs dois códigos precisam ser iguais.") }
            }
        }
        runOnUiThread {
            if (!waiting.isShowing || isFinishing || isDestroyed) return@runOnUiThread
            waiting.dismiss()
            result.onSuccess { key ->
                runCatching {
                    RecentDevices.save(this, device.host, key)
                    SettingsStore.setRemoteHost(this, device.host)
                    remoteConnection.select("Chave salva")
                    mode = 1
                    render()
                    message("Pareamento concluído.")
                    refreshRemote(silent = false)
                }.onFailure { message("Erro ao salvar pareamento: ${it.message}") }
            }.onFailure { showAppNotice("Não foi possível conectar",
                it.message ?: "Tente novamente em 30 segundos.", R.drawable.ic_shield) }
        }
    }
}
