package alsistemas.uaicelular.ui

internal object SettingsNewsPolicy {
    const val PAGE_SIZE = 12
    fun filter(entries: List<Pair<String, String>>, query: String): List<Pair<String, String>> =
        entries.filter { (title, detail) -> SettingsSearchPolicy.matches(query, "$title $detail") }
}
