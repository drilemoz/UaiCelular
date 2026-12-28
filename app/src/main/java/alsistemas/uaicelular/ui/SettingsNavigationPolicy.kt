package alsistemas.uaicelular.ui

/** Only primary sections are valid return destinations for the settings screen. */
internal object SettingsNavigationPolicy {
    fun isMain(mode: Int): Boolean = mode == 0 || mode == 1 || mode == 5
    fun returnMode(mode: Int): Int = if (isMain(mode)) mode else 1
}

/** Transient search/category context, independent of the selected settings destination. */
internal data class SettingsHubState(val query: String = "", val category: String? = null) {
    fun back(): SettingsHubState? = when {
        query.isNotEmpty() -> copy(query = "")
        category != null -> copy(category = null)
        else -> null
    }
}
