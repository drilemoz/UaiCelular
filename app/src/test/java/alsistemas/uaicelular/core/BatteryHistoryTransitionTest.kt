package alsistemas.uaicelular.core

import org.junit.Assert.*
import org.junit.Test

class BatteryHistoryTransitionTest {
    @Test fun reconnectAtSamePercentClosesAndStartsSeparateSessions() {
        val charge = BatterySessionMath.mode(2, 1)
        val unplugged = BatterySessionMath.mode(3, 0)
        val reconnected = BatterySessionMath.mode(2, 1)
        assertEquals("CHARGE", charge)
        assertEquals("DISCHARGE", unplugged)
        assertTrue(BatterySessionMath.shouldClose(charge, unplugged, false, false))
        assertTrue(BatterySessionMath.canBegin(unplugged, 42))
        assertTrue(BatterySessionMath.shouldClose(unplugged, reconnected, false, false))
        assertTrue(BatterySessionMath.canBegin(reconnected, 42))
    }
    @Test fun duplicateEventKeepsSession() {
        assertFalse(BatterySessionMath.shouldClose("CHARGE", "CHARGE", false, false))
    }
    @Test fun sourceChangeAndGapsCloseSession() {
        assertTrue(BatterySessionMath.shouldClose("CHARGE", "CHARGE", true, false))
        assertTrue(BatterySessionMath.shouldClose("CHARGE", "CHARGE", false, true))
    }
    @Test fun unpluggedWithTransientChargingStatus() {
        assertEquals("DISCHARGE", BatterySessionMath.mode(2, 0))
    }
    @Test fun noInventedSessionForUnknownOrFull() {
        assertEquals("UNKNOWN", BatterySessionMath.mode(1, 0))
        assertEquals("UNKNOWN", BatterySessionMath.mode(5, 1))
        assertFalse(BatterySessionMath.canBegin("UNKNOWN", 42))
        assertFalse(BatterySessionMath.canBegin("CHARGE", 100))
        assertFalse(BatterySessionMath.canBegin("DISCHARGE", 0))
    }
    @Test fun pluggedButDischargingRemainsDischarge() {
        assertEquals("DISCHARGE", BatterySessionMath.mode(3, 1))
    }
}
