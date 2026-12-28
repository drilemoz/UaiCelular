package alsistemas.uaicelular.ui

import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Test

class ToolLayoutPolicyTest {
    @Test fun narrowWidthsStack() {
        assertTrue(ToolLayoutPolicy.stack(320, 1f))
        assertTrue(ToolLayoutPolicy.stack(359, 1f))
        assertFalse(ToolLayoutPolicy.stack(360, 1f))
    }
    @Test fun largeFontsStackEvenOnTablet() {
        assertFalse(ToolLayoutPolicy.stack(800, 1.25f))
        assertTrue(ToolLayoutPolicy.stack(800, 1.26f))
        assertTrue(ToolLayoutPolicy.stack(393, 2f))
    }
    @Test fun decorativeSymbolMakesRoomForText() {
        assertFalse(ToolLayoutPolicy.showHeaderSymbol(320, 1f))
        assertFalse(ToolLayoutPolicy.showHeaderSymbol(393, 1.5f))
        assertTrue(ToolLayoutPolicy.showHeaderSymbol(393, 1f))
    }
}
