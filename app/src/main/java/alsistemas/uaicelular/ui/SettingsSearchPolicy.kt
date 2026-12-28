package alsistemas.uaicelular.ui

import java.text.Normalizer
import java.util.Locale

/** Pesquisa apenas textos do catálogo; não executa ações. */
internal object SettingsSearchPolicy {
    /** Filtra cada categoria sem reordenar entradas nem eliminar atalhos repetidos. */
    fun <G, E> groupResults(groups: List<G>, entries: (G) -> List<E>,
        include: (G, E) -> Boolean): List<Pair<G, List<E>>> = groups.mapNotNull { group ->
        val matched = entries(group).filter { include(group, it) }
        if (matched.isEmpty()) null else group to matched
    }

    fun fold(value: String): String = Normalizer.normalize(value, Normalizer.Form.NFD)
        .replace(Regex("\\p{M}+"), "").lowercase(Locale.ROOT).trim()

    fun matches(query: String, text: String): Boolean {
        val normalized = fold(query)
        return normalized.isEmpty() || fold(text).contains(normalized)
    }
}
