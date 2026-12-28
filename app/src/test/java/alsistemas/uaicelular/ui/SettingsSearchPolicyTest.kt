package alsistemas.uaicelular.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsSearchPolicyTest {
    @Test fun accentInsensitive() = assertTrue(SettingsSearchPolicy.matches("permissoes", "Central de permissões"))
    @Test fun ignoresCaseAndOuterSpaces() = assertTrue(SettingsSearchPolicy.matches("  GPS  ", "Recuperação e GPS"))
    @Test fun blankQueryMatches() = assertTrue(SettingsSearchPolicy.matches("   ", "Aparência"))
    @Test fun noFalseMatch() = assertFalse(SettingsSearchPolicy.matches("inexistente", "Aparência"))
    @Test fun phraseMatch() = assertTrue(SettingsSearchPolicy.matches("bateria local", "Bateria local contínua"))
    @Test fun foldAccent() = assertEquals("aparencia", SettingsSearchPolicy.fold("APARÊNCIA"))
}
