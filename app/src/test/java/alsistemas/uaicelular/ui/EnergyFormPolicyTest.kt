package alsistemas.uaicelular.ui

import org.junit.Assert.*
import org.junit.Test

class EnergyFormPolicyTest {
    @Test fun integers() {
        assertEquals(1, EnergyFormPolicy.integer("1", 1..1440))
        assertEquals(1440, EnergyFormPolicy.integer("1440", 1..1440))
        assertNull(EnergyFormPolicy.integer("0", 1..1440))
        assertNull(EnergyFormPolicy.integer("1441", 1..1440))
        assertNull(EnergyFormPolicy.integer("1,5", 1..1440))
        assertEquals(0, EnergyFormPolicy.integer("0", 0..240))
    }
    @Test fun alertLimitsAndSessionSelection() {
        assertEquals(50, EnergyFormPolicy.integer("50", 50..100))
        assertEquals(100, EnergyFormPolicy.integer("100", 50..100))
        assertNull(EnergyFormPolicy.integer("49", 50..100))
        assertNull(EnergyFormPolicy.integer("101", 50..100))
        assertEquals(5, EnergyFormPolicy.integer("5", 5..40))
        assertNull(EnergyFormPolicy.integer("41", 5..40))
        assertEquals(55, EnergyFormPolicy.integer("55", 38..55))
        assertNull(EnergyFormPolicy.integer("37", 38..55))
        assertTrue(EnergyFormPolicy.distinctSessions(0, 1, 2))
        assertFalse(EnergyFormPolicy.distinctSessions(0, 0, 2))
        assertFalse(EnergyFormPolicy.distinctSessions(0, 2, 2))
        assertFalse(EnergyFormPolicy.distinctSessions(-1, 1, 2))
    }
    @Test fun decimals() {
        assertEquals(5.1, EnergyFormPolicy.decimal("5,10", 4.5..5.5)!!, 0.00001)
        assertEquals(5.1, EnergyFormPolicy.decimal("5.10", 4.5..5.5)!!, 0.00001)
        assertNull(EnergyFormPolicy.decimal("", 0.0..36.0))
        assertNull(EnergyFormPolicy.decimal("NaN", 0.0..36.0))
        assertNull(EnergyFormPolicy.decimal("Infinity", 0.0..36.0))
        assertNull(EnergyFormPolicy.decimal("5,6", 4.5..5.5))
    }
}
