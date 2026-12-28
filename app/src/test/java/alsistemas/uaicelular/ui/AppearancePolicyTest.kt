package alsistemas.uaicelular.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppearancePolicyTest {
    @Test fun amoledDoesNotDependOnSystemNightMode() {
        assertTrue(AppearancePolicy.isDark("amoled", false))
        assertTrue(AppearancePolicy.isAmoled("amoled"))
        assertFalse(AppearancePolicy.isAmoled("dark"))
        assertFalse(AppearancePolicy.isDark("light", true))
        assertTrue(AppearancePolicy.isDark("system", true))
        assertFalse(AppearancePolicy.isDark("system", false))
    }

    @Test fun navigationIndicatorFitsNarrowScreens() {
        assertEquals(40, AppearancePolicy.navigationIndicatorWidthDp(260))
        assertEquals(48, AppearancePolicy.navigationIndicatorWidthDp(320))
        assertEquals(48, AppearancePolicy.navigationIndicatorWidthDp(359))
        assertEquals(60, AppearancePolicy.navigationIndicatorWidthDp(360))
        assertEquals(60, AppearancePolicy.navigationIndicatorWidthDp(393))
    }

    @Test fun secondaryActionsDoNotCrowdOnSmallScreens() {
        assertTrue(AppearancePolicy.stackSecondaryActions(320, 1f))
        assertTrue(AppearancePolicy.stackSecondaryActions(393, 1.4f))
        assertFalse(AppearancePolicy.stackSecondaryActions(393, 1f))
        assertEquals(96, AppearancePolicy.navigationHeightDp(2f))
        assertEquals(76, AppearancePolicy.navigationHeightDp(1.4f))
        assertEquals(60, AppearancePolicy.navigationHeightDp(1f))
        assertEquals(3, AppearancePolicy.actionLabelLines(1.25f))
    }
}
