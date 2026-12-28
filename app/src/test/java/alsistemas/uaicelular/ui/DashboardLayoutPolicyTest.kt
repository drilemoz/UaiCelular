package alsistemas.uaicelular.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class DashboardLayoutPolicyTest {
    @Test fun narrowAndAccessibleLayoutsUseOneColumn() {
        assertEquals(1, DashboardLayoutPolicy.columns(320, 1f))
        assertEquals(1, DashboardLayoutPolicy.columns(359, 1f))
        assertEquals(1, DashboardLayoutPolicy.columns(393, 1.21f))
        assertEquals(1, DashboardLayoutPolicy.columns(800, 2f))
    }
    @Test fun normalPhonesAndTabletsUseMoreColumns() {
        assertEquals(2, DashboardLayoutPolicy.columns(360, 1f))
        assertEquals(2, DashboardLayoutPolicy.columns(393, 1.2f))
        assertEquals(2, DashboardLayoutPolicy.columns(599, 1f))
        assertEquals(3, DashboardLayoutPolicy.columns(600, 1f))
        assertEquals(3, DashboardLayoutPolicy.columns(800, 1.2f))
    }
}
