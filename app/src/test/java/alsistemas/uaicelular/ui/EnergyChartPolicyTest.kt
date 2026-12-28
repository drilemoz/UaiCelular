package alsistemas.uaicelular.ui

import org.junit.Assert.*
import org.junit.Test
import java.util.Locale

class EnergyChartPolicyTest {
    @Test fun chartHeightRespectsFontScale() {
        assertEquals(216, EnergyChartPolicy.chartHeightDp(1f))
        assertEquals(216, EnergyChartPolicy.chartHeightDp(.85f))
        assertEquals(270, EnergyChartPolicy.chartHeightDp(1.5f))
        assertTrue(EnergyChartPolicy.chartHeightDp(2f) > 270)
        assertEquals(EnergyChartPolicy.chartHeightDp(2.4f), EnergyChartPolicy.chartHeightDp(4f))
    }
    @Test fun zeroReferenceOnlyForSignedCurrent() {
        assertTrue(EnergyChartPolicy.isZeroReference("ma", 0.0, 800.0, 0f))
        assertTrue(EnergyChartPolicy.isZeroReference("ma", -800.0, 0.0, 1f))
        assertTrue(EnergyChartPolicy.isZeroReference("ma", -200.0, 800.0, .2f))
        assertFalse(EnergyChartPolicy.isZeroReference("ma", -200.0, 800.0, .25f))
        assertFalse(EnergyChartPolicy.isZeroReference("percent", 0.0, 100.0, 0f))
        assertFalse(EnergyChartPolicy.isZeroReference("ma", 0.0, 0.0, 0f))
    }

    @Test fun positiveIncludesZero() { assertEquals(0.0 to 810.0, EnergyChartPolicy.bounds("ma", 100.0, 800.0, 10.0)) }
    @Test fun negativeIncludesZero() { assertEquals(-810.0 to 0.0, EnergyChartPolicy.bounds("ma", -800.0, -100.0, 10.0)) }
    @Test fun mixedHasZeroTick() { assertTrue(EnergyChartPolicy.tickRatios("ma", -200.0, 800.0).any { kotlin.math.abs(it - .2f) < .0001f }) }
    @Test fun percentStaysInRange() { assertEquals(0.0 to 100.0, EnergyChartPolicy.bounds("percent", 0.0, 100.0, 12.0)) }
    @Test fun axisUsesSignedCurrentAndNeutralZero() {
        assertEquals("+730", BatteryDashboardPolicy.axisLabel("ma", 730.0, Locale.US))
        assertEquals("-420", BatteryDashboardPolicy.axisLabel("ma", -420.0, Locale.US))
        assertEquals("0", BatteryDashboardPolicy.axisLabel("ma", -.1, Locale.US))
    }
}
