package alsistemas.uaicelular.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BatteryPresentationMathTest {
    @Test fun keepsNegativeCurrentWhileCharging() {
        assertEquals(-428.0, requireNotNull(BatteryPresentationMath.visualCurrentMa(-428.0, statusCode = 2)), 0.001)
        assertFalse(BatteryPresentationMath.isVisuallyAdjusted(-428.0, statusCode = 2))
    }

    @Test fun flipsPositiveCurrentForDischargingDisplayOnly() {
        assertEquals(-949.0, requireNotNull(BatteryPresentationMath.visualCurrentMa(949.0, statusCode = 3)), 0.001)
        assertTrue(BatteryPresentationMath.isVisuallyAdjusted(949.0, statusCode = 3))
        assertEquals("-949 mA", BatteryPresentationMath.currentText(949.0, statusCode = 3))
    }

    @Test fun sessionKindCanDriveDischargePresentation() {
        assertEquals(-437.0, requireNotNull(BatteryPresentationMath.visualCurrentMa(437.0, kind = "DISCHARGE")), 0.001)
        assertEquals("Saída líquida da bateria", BatteryPresentationMath.directionLabel(437.0, kind = "DISCHARGE"))
    }
    @Test fun signsRepresentNetFlowAndZeroIsNeutral() {
        val previous = java.util.Locale.getDefault()
        try {
            java.util.Locale.setDefault(java.util.Locale.US)
            assertEquals("+730 mA", BatteryPresentationMath.currentText(730.0, 2))
            assertEquals("-420 mA", BatteryPresentationMath.currentText(-420.0, 3))
            assertEquals("-420 mA", BatteryPresentationMath.currentText(-420.0, 2))
            assertEquals("+2.92 W", BatteryPresentationMath.powerText(4000, 730.0, 2))
            assertEquals("-1.68 W", BatteryPresentationMath.powerText(4000, -420.0, 3))
            assertEquals("0 mA", BatteryPresentationMath.currentText(0.0, 2))
            assertEquals("0.00 W", BatteryPresentationMath.powerText(4000, -0.1, 2))
            assertEquals("—", BatteryPresentationMath.currentText(null, 2))
            assertEquals("—", BatteryPresentationMath.powerText(-1, 730.0, 2))
        } finally { java.util.Locale.setDefault(previous) }
    }
}
