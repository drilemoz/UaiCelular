package alsistemas.uaicelular.ui

import org.junit.Assert.*
import org.junit.Test

class ControllerHeaderStateTest {
    @Test fun labelsPreserveExistingActions() {
        assertEquals("Conectar", ControllerHeaderState().primaryLabel)
        assertEquals("Verificar", ControllerHeaderState(connection = "waiting").primaryLabel)
        assertEquals("Opções", ControllerHeaderState(connection = "offline").primaryLabel)
        for (state in listOf("connected", "loading")) {
            assertEquals("Desconectar", ControllerHeaderState(connection = state).primaryLabel)
            assertTrue(ControllerHeaderState(connection = state).disconnectAction)
        }
    }
    @Test fun recoveredProbeIsNotAnErrorOrConnection() {
        val state = ControllerHeaderState(connection = "offline", recovered = true)
        assertFalse(state.showError)
        assertFalse(state.disconnectAction)
        assertTrue(state.copy(recovered = false).showError)
    }
}
