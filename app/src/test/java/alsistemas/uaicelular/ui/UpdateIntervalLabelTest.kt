package alsistemas.uaicelular.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class UpdateIntervalLabelTest {
    @Test fun supportedIntervals() {
        assertEquals(listOf("30 minutos", "1 hora", "3 horas", "6 horas", "12 horas", "24 horas"),
            listOf(30, 60, 180, 360, 720, 1440).map(UpdateIntervalLabel::format))
    }
    @Test fun fractionalHoursStayInMinutes() { assertEquals("90 minutos", UpdateIntervalLabel.format(90)) }
}
