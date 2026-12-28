package alsistemas.uaicelular.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SettingsHubStateTest {
    @Test fun clearsQueryBeforeCategory() {
        val state = SettingsHubState("energia", "APARÊNCIA E APLICATIVO")
        assertEquals(SettingsHubState(category = state.category), state.back())
        assertEquals(SettingsHubState(), state.back()?.back())
        assertNull(state.back()?.back()?.back())
    }
    @Test fun searchWithoutCategoryReturnsToIndex() {
        assertEquals(SettingsHubState(), SettingsHubState("bateria").back())
    }
    @Test fun emptyIndexExits() {
        assertNull(SettingsHubState().back())
    }
    @Test fun blankInputCanBeCleared() {
        assertEquals(SettingsHubState(), SettingsHubState(" ").back())
    }
}
