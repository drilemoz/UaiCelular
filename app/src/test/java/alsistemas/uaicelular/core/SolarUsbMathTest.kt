package alsistemas.uaicelular.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class SolarUsbMathTest {
    @Test fun manualUsbPowerMatchesObservedNumbers() {
        val reading = SolarUsbReading(20.30, 5.10, 0.73, 0)
        assertEquals(3.723, reading.powerW, 0.0001)
        assertEquals(0.0, reading.estimatedWh, 0.0001)
    }
    @Test fun energyOnlyForDeclaredTime() {
        val reading = SolarUsbReading(20.30, 5.10, 0.73, 120)
        assertEquals(7.446, reading.estimatedWh, 0.0001)
    }
    @Test fun rejectsInvalidAndNonFiniteUsbInput() {
        assertThrows(IllegalArgumentException::class.java) { SolarUsbReading(20.3, 9.0, 0.73, 0) }
        assertThrows(IllegalArgumentException::class.java) { SolarUsbReading(Double.NaN, 5.1, 0.73, 0) }
        assertThrows(IllegalArgumentException::class.java) { SolarUsbReading(20.3, 5.1, 0.73, 300) }
    }
}
