package alsistemas.uaicelular.ui

/** Alterações estruturais exigem reconstruir os atalhos, não somente os indicadores. */
internal data class EnergyRefreshKey(val paired: Boolean, val runningId: String?, val runningKind: String?,
    val paused: Boolean, val hasAutomaticSession: Boolean)
