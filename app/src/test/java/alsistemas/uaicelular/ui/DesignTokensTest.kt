package alsistemas.uaicelular.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.pow

class DesignTokensTest {
    private fun luminance(color: Int): Double {
        fun channel(shift: Int): Double {
            val v = ((color ushr shift) and 255) / 255.0
            return if (v <= 0.04045) v / 12.92 else ((v + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * channel(16) + 0.7152 * channel(8) + 0.0722 * channel(0)
    }
    private fun contrast(a: Int, b: Int): Double {
        val x = luminance(a)
        val y = luminance(b)
        return (maxOf(x, y) + 0.05) / (minOf(x, y) + 0.05)
    }
    @Test fun themesRespectSystemAndAmoled() {
        assertEquals(DesignTokens.palette("light", true), DesignTokens.palette("system", false))
        assertEquals(DesignTokens.palette("dark", false), DesignTokens.palette("system", true))
        val amoled = DesignTokens.palette("amoled", false)
        assertEquals(0xFF000000.toInt(), amoled.background)
        assertEquals(amoled, DesignTokens.palette("amoled", true))
        assertNotEquals(amoled, DesignTokens.palette("dark", true))
    }
    @Test fun textAndPrimaryRolesMeetNormalTextContrast() {
        for (mode in listOf("light", "dark", "amoled")) {
            val p = DesignTokens.palette(mode, false)
            for (bg in listOf(p.background, p.surface, p.field)) {
                for (fg in listOf(p.text, p.muted, p.primary, p.warning, p.danger, p.secondary)) {
                    assertTrue("$mode: ${contrast(fg, bg)}", contrast(fg, bg) >= 4.5)
                }
            }
            assertTrue(contrast(p.onPrimary, p.primary) >= 4.5)
            assertTrue(contrast(p.primary, p.primaryContainer) >= 4.5)
        }
    }
}
