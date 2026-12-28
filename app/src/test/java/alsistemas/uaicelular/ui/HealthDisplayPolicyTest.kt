package alsistemas.uaicelular.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class HealthDisplayPolicyTest {
    @Test fun labels() {
        assertEquals("Normal", HealthDisplayPolicy.levelLabel("NORMAL"))
        assertEquals("Atenção", HealthDisplayPolicy.levelLabel("WARNING"))
        assertEquals("Crítico", HealthDisplayPolicy.levelLabel("CRITICAL"))
        assertEquals("Sem avaliação", HealthDisplayPolicy.levelLabel("UNKNOWN"))
        assertEquals("Sem avaliação", HealthDisplayPolicy.levelLabel(""))
    }
}
