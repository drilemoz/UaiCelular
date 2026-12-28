package alsistemas.uaicelular.ui

/** Presentation state only. Connection and authorization remain in the existing controller. */
internal data class ControllerHeaderState(
    val title: String = "",
    val kind: String = "",
    val status: String = "",
    val updated: String = "",
    val connection: String = "",
    val recovered: Boolean = false
) {
    val primaryLabel: String get() = when (connection) {
        "connected", "loading" -> "Desconectar"
        "offline" -> "Opções"
        "waiting" -> "Verificar"
        else -> "Conectar"
    }
    val disconnectAction: Boolean get() = connection == "connected" || connection == "loading"
    val showError: Boolean get() = connection == "offline" && !recovered
}
