package alsistemas.uaicelular.core

import org.junit.Assert.assertEquals
import org.junit.Test

class MonitorNotificationContentTest {
    private val battery = MonitorNotificationContent.Battery(32, "Carregando", 39.9, 658.0,
        152L, 12.0, 100_000L)

    @Test fun compactTitleIncludesMeasurements() {
        assertEquals("32% · 39,9 °C · +658 mA", MonitorNotificationContent.title(battery))
    }
    @Test fun contradictoryCurrentIsNotMisrepresented() {
        assertEquals("32% · 39,9 °C · — mA", MonitorNotificationContent.title(battery.copy(state="Descarregando")))
    }
    @Test fun signedNetCurrentWhilePluggedOrDischarging() {
        assertEquals("32% · 39,9 °C · -350 mA", MonitorNotificationContent.title(battery.copy(currentMa=-350.0)))
        assertEquals("32% · 39,9 °C · -350 mA", MonitorNotificationContent.title(battery.copy(state="Descarregando", currentMa=-350.0)))
        assertEquals("32% · 39,9 °C · 0 mA", MonitorNotificationContent.title(battery.copy(currentMa=0.0)))
        assertEquals("32% · 39,9 °C · — mA", MonitorNotificationContent.title(battery.copy(currentMa=null)))
    }
    @Test fun expandedBodyContainsOnlyForecastRemoteAndOptionalLive() {
        assertEquals("Previsão indisponível\nRemoto: sem leitura recente", MonitorNotificationContent.expandedText("Previsão indisponível", "Remoto: sem leitura recente", false))
        assertEquals("Previsão indisponível\nRemoto: sem leitura recente\nAvisos remotos em tempo real ativados", MonitorNotificationContent.expandedText("Previsão indisponível", "Remoto: sem leitura recente", true))
    }
    @Test fun forecastIsNotInvented() {
        assertEquals("Previsão indisponível", MonitorNotificationContent.batteryLine(battery.copy(forecastMinutes=null)))
    }
    @Test fun forecastUsesObservedSession() {
        org.junit.Assert.assertTrue(MonitorNotificationContent.batteryLine(battery, 100_000L).startsWith("100% previsto: ~"))
    }
    @Test fun staleBatteryIsNotPresentedAsCurrent() {
        assertEquals(null, MonitorNotificationContent.valid(battery, 300_001L))
        assertEquals(battery, MonitorNotificationContent.valid(battery, 150_000L))
    }
    @Test fun remoteLastResponseIsNotCalledConnected() {
        assertEquals("Remoto (Redmi): última resposta há 2 min",
            MonitorNotificationContent.remoteLine("Redmi", 10_000L, 130_000L))
    }
    @Test fun unknownMeasurementsAreOmitted() {
        val unknown = MonitorNotificationContent.Battery(null, "", Double.NaN, null, null, null, 1L)
        assertEquals("Bateria · sem dados", MonitorNotificationContent.title(unknown))
        assertEquals("Estado indisponível", MonitorNotificationContent.batteryLine(unknown))
    }
}
