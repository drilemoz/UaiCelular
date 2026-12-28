package alsistemas.uaicelular.ui

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.widget.LinearLayout
import alsistemas.uaicelular.core.Ipv4Suggestion
import alsistemas.uaicelular.core.RecentDevices
import alsistemas.uaicelular.core.SettingsStore
import alsistemas.uaicelular.transport.PairingCode
import java.net.Inet4Address

/** Cabeçalho do controlador em linhas independentes; evita compressão em 320-360 dp. */
internal fun MainActivity.renderController() {
    val host = SettingsStore.getRemoteHost(this)
    val saved = RecentDevices.list(this).firstOrNull { it.host == host }
    val remoteName = remoteConnection.cached?.optJSONObject("battery")?.optString("device")
        ?.takeIf { remoteConnection.cachedHost == host && it.isNotBlank() }
    val titleText = if (saved?.customName == true) saved.name
        else remoteName ?: saved?.name ?: "Nenhum aparelho selecionado"
    controllerHeaderState.value = ControllerHeaderState(title = titleText,
        kind = if (host.isBlank()) "Escolha um aparelho" else connectionKind(host))
    updateConnectionLabels()
    content.addView(energyCompose {
        ControllerHeaderContent(
            state = controllerHeaderState.value,
            onChoose = { showConnectionChooser() },
            onRename = {
                RecentDevices.list(this).firstOrNull { it.host == host }
                    ?.let { renameSavedDevice(it, returnToChooser = false) }
                    ?: showAppNotice("Renomear", "Pareie ou salve este aparelho primeiro.")
            },
            onPrimary = {
                when (effectiveConnectionState()) {
                    "connected", "loading" -> disconnectCurrent()
                    "waiting" -> refreshRemote(silent = false)
                    else -> showConnectionChooser()
                }
            },
            onRefresh = { refreshRemote(silent = false) },
            onDiagnostics = { openConnectionDiagnostics() },
            onDetails = {
                val current = remoteConnection.cached?.takeIf { remoteConnection.cachedHost == host }
                if (current != null) showRemoteDetailsDialog(current)
                else showAppNotice("Detalhes", "Atualize o aparelho para obter as informações remotas.")
            }
        )
    })
    gap(12)
    resultBox = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    content.addView(resultBox)
    updateConnectionLabels()
    val cached = remoteConnection.cached
    if (cached != null && remoteConnection.cachedHost == host) displayResult(cached, fromCache = true)
    else displayEmptyRemoteDashboard()
    if (remoteConnection.state == "offline") {
        resultBox?.addView(connectionIssueCard(host), 0)
    }
}

internal fun MainActivity.effectiveConnectionState(): String {
    val host = SettingsStore.getRemoteHost(this)
    return remoteConnection.effectiveState(host)
}

internal fun MainActivity.updateConnectionLabels() {
    val host = SettingsStore.getRemoteHost(this)
    val hasKey = host.isNotBlank() && RecentDevices.key(this, host) != null
    val actualState = effectiveConnectionState()
    val diagnostic = alsistemas.uaicelular.core.ConnectionHealthStore.status(this, host)
    val probeRecovered = actualState == "offline" && diagnostic.lastSuccessMs > remoteConnection.lastAttemptMs &&
        System.currentTimeMillis() - diagnostic.lastSuccessMs <= 45_000L
    val text = when {
        probeRecovered -> "◌ Sonda respondeu; atualizando painel"
        else -> when (actualState) {
        "connected" -> "● Resposta recente"
        "offline" -> "● Sem resposta"
        "waiting" -> "◌ Aguardando nova verificação"
        "loading" -> "◌ Atualizando…"
        else -> "Não conectado"
        }
    }
    val updated = when {
        !hasKey -> "Selecione uma forma de conexão no botão Conectar"
        actualState == "offline" -> "Última tentativa: ${formatDate(remoteConnection.lastAttemptMs)}" +
            if (remoteConnection.cachedHost == host && remoteConnection.lastSuccessMs > 0L)
                " · última leitura: ${formatDate(remoteConnection.lastSuccessMs)}" else ""
        remoteConnection.lastSuccessMs > 0 && remoteConnection.cachedHost == host ->
            "Leitura: ${formatDate(remoteConnection.lastSuccessMs)}" +
                (remoteConnection.lastRoundTripMs?.let { " · ${it} ms" } ?: "")
        else -> remoteConnection.message ?: "Aguardando resposta de $host"
    }
    controllerHeaderState.value = controllerHeaderState.value.copy(
        status = text, updated = updated, connection = actualState,
        recovered = probeRecovered)
}

internal fun MainActivity.networkIcon(host: String): String = when {
    host.isBlank() -> "○"
    localWifiPrefix()?.let { host.startsWith(it) } == true -> "📶"
    PairingCode.isPrivateIpv4(host) -> "📡"
    else -> "🛡"
}

internal fun MainActivity.connectionKind(host: String): String = when {
    host.isBlank() -> "Sem aparelho"
    localWifiPrefix()?.let { host.startsWith(it) } == true -> "IP da rede local"
    PairingCode.isPrivateIpv4(host) -> "IP privado / VPN"
    else -> "VPN / nome de rede"
}

/** Apenas o IP da interface de rede Wi-Fi ativa; sem supor prefixos de outras redes. */
internal fun MainActivity.localWifiPrefix(): String? {
    return try {
        val manager = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = manager.activeNetwork
        val capabilities = network?.let { manager.getNetworkCapabilities(it) }
        if (network == null || capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) != true) null
        else manager.getLinkProperties(network)?.linkAddresses?.firstNotNullOfOrNull { link ->
            val ip = link.address as? Inet4Address ?: return@firstNotNullOfOrNull null
            if (!ip.isSiteLocalAddress) return@firstNotNullOfOrNull null
            Ipv4Suggestion.prefix(ip.hostAddress.orEmpty(), link.prefixLength)
        }
    } catch (_: Exception) { null }
}
