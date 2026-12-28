package alsistemas.uaicelular.ui

/** Estado observado do serviço, independente da preferência local. */
internal object LocalBatteryStatus {
    fun label(enabled: Boolean, active: Boolean, remote: Boolean): String = when {
        active && remote -> "Coleta compartilhada com o Monitorado"
        active -> "Coleta em andamento neste aparelho"
        enabled -> "Aguardando retomada"
        else -> "Coleta inativa"
    }
}
