package alsistemas.uaicelular.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class LocalBatteryStatusTest {
    @Test fun distinguishesPreferenceFromActualCollection() {
        assertEquals("Coleta inativa", LocalBatteryStatus.label(false, false, false))
        assertEquals("Aguardando retomada", LocalBatteryStatus.label(true, false, false))
        assertEquals("Aguardando retomada", LocalBatteryStatus.label(true, false, true))
        assertEquals("Coleta em andamento neste aparelho", LocalBatteryStatus.label(true, true, false))
        assertEquals("Coleta compartilhada com o Monitorado", LocalBatteryStatus.label(false, true, true))
        assertEquals("Coleta compartilhada com o Monitorado", LocalBatteryStatus.label(true, true, true))
        assertEquals("Coleta em andamento neste aparelho", LocalBatteryStatus.label(false, true, false))
        assertEquals("Coleta inativa", LocalBatteryStatus.label(false, false, true))
    }
}
