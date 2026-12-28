package alsistemas.uaicelular.ui

/** Estado visual: não inicia serviços nem altera autorizações. */
internal enum class MonitorLocalStatus(val label: String, val detail: String) {
    INACTIVE("Monitoramento inativo", "Acesso remoto parado"),
    RUNNING("Monitoramento ativo", "Disponível na rede"),
    RECOVERING("Rede em recuperação", "Serviço ativo · aguardando rede"),
    STOPPED("Serviço sem execução", "Aguardando serviço");

    companion object {
        fun from(enabled: Boolean, running: Boolean, serviceActive: Boolean): MonitorLocalStatus = when {
            !enabled -> INACTIVE
            running -> RUNNING
            serviceActive -> RECOVERING
            else -> STOPPED
        }
    }
}
