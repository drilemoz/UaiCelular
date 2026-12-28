package alsistemas.uaicelular.ui

/** Tradução visual somente; não calcula nem modifica o estado térmico. */
internal object HealthDisplayPolicy {
    fun levelLabel(level: String): String = when (level) {
        "NORMAL" -> "Normal"
        "WARNING" -> "Atenção"
        "CRITICAL" -> "Crítico"
        else -> "Sem avaliação"
    }
}
