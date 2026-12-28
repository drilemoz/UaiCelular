package alsistemas.uaicelular.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsNavigationPolicyTest {
    @Test fun mainDestinations() = listOf(0, 1, 5).forEach { assertTrue(SettingsNavigationPolicy.isMain(it)) }
    @Test fun noSettingsOrSecondaryDestinations() = listOf(2, 3, 4, -1, 99).forEach { assertFalse(SettingsNavigationPolicy.isMain(it)) }
    @Test fun preservesMainReturn() = listOf(0, 1, 5).forEach { assertEquals(it, SettingsNavigationPolicy.returnMode(it)) }
    @Test fun fallbackForSecondaryOrInvalidReturn() = listOf(2, 3, 4, -1, 99).forEach { assertEquals(1, SettingsNavigationPolicy.returnMode(it)) }
}
