package alsistemas.uaicelular.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class EnergyRefreshKeyTest {
    private val base = EnergyRefreshKey(true, "test-a", "SOLAR", false, true)

    @Test fun sameStructure() = assertEquals(base, base.copy())
    @Test fun pairingChanges() = assertNotEquals(base, base.copy(paired = false))
    @Test fun testChanges() = assertNotEquals(base, base.copy(runningId = "test-b"))
    @Test fun testKindChanges() = assertNotEquals(base, base.copy(runningKind = "ELECTRIC"))
    @Test fun pausedChanges() = assertNotEquals(base, base.copy(paused = true))
    @Test fun sessionChanges() = assertNotEquals(base, base.copy(hasAutomaticSession = false))
}
