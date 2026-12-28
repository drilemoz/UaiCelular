package alsistemas.uaicelular.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class MonitorLocalStatusTest {
    @Test fun allCombinations() {
        for (enabled in listOf(false, true)) for (running in listOf(false, true)) for (service in listOf(false, true)) {
            val expected = if (!enabled) MonitorLocalStatus.INACTIVE else if (running) MonitorLocalStatus.RUNNING else if (service) MonitorLocalStatus.RECOVERING else MonitorLocalStatus.STOPPED
            assertEquals(expected, MonitorLocalStatus.from(enabled, running, service))
        }
    }
}
