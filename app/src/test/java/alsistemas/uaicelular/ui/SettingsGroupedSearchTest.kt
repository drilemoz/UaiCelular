package alsistemas.uaicelular.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class SettingsGroupedSearchTest {
    private val groups = listOf("Primeiro" to listOf("Aparência", "Energia"),
        "Segundo" to listOf("Sobre"), "Terceiro" to listOf("Energia"))

    @Test fun omitsEmptyGroupsAndPreservesOrderAndRepeatedEntries() {
        val result = SettingsSearchPolicy.groupResults(groups, { it.second }) { _, entry -> entry == "Energia" }
        assertEquals(listOf("Primeiro", "Terceiro"), result.map { it.first.first })
        assertEquals(listOf("Energia", "Energia"), result.flatMap { it.second })
    }

    @Test fun matchesCategoryTextAndKeepsOrder() {
        val result = SettingsSearchPolicy.groupResults(groups, { it.second }) { group, entry ->
            SettingsSearchPolicy.matches("primeiro", "${group.first} $entry")
        }
        assertEquals(listOf("Aparência", "Energia"), result.single().second)
    }

    @Test fun emptyResults() {
        assertEquals(emptyList<Any>(), SettingsSearchPolicy.groupResults(groups, { it.second }) { _, _ -> false })
    }
}
