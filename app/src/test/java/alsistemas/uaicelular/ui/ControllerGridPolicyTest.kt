package alsistemas.uaicelular.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class ControllerGridPolicyTest {
    @Test fun fourColumnsOnTypicalPhones() {
        for (width in listOf(292f, 332f, 365f, 600f)) {
            assertEquals(4, ControllerGridPolicy.columns(width, 1f))
            assertEquals(4, ControllerGridPolicy.columns(width, 1.2f))
        }
    }
    @Test fun smallerWidthOrLargerTextReducesColumns() {
        assertEquals(2, ControllerGridPolicy.columns(287f, 1f))
        assertEquals(2, ControllerGridPolicy.columns(332f, 1.3f))
        assertEquals(1, ControllerGridPolicy.columns(332f, 2f))
        assertEquals(1, ControllerGridPolicy.columns(219f, 1f))
    }
}
