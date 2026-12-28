package alsistemas.uaicelular.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class SettingsNewsPolicyTest {
    private val entries = listOf("Energia (alpha.159)" to "Medição local", "Ajustes (alpha.162)" to "Navegação", "Correção (alpha.161)" to "Gráfico")
    @Test fun blankQueryPreservesOrder() { assertEquals(entries, SettingsNewsPolicy.filter(entries, "  ")) }
    @Test fun matchesTitleAndVersion() { assertEquals(listOf(entries[1]), SettingsNewsPolicy.filter(entries, "ALPHA.162")) }
    @Test fun matchesDescriptionWithoutAccent() { assertEquals(listOf(entries[0]), SettingsNewsPolicy.filter(entries, "medicao")) }
    @Test fun matchesMultipleInOriginalOrder() { assertEquals(entries, SettingsNewsPolicy.filter(entries, "alpha")) }
    @Test fun noMatchReturnsEmpty() { assertEquals(emptyList<Pair<String, String>>(), SettingsNewsPolicy.filter(entries, "inexistente")) }
    @Test fun pageSizeIsTwelve() { assertEquals(12, SettingsNewsPolicy.PAGE_SIZE) }
}
