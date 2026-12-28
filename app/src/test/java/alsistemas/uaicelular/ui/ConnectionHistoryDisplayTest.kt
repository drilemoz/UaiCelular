package alsistemas.uaicelular.ui

import alsistemas.uaicelular.core.ConnectionHealthMath.Sample
import org.junit.Assert.assertEquals
import org.junit.Test

class ConnectionHistoryDisplayTest {
    @Test fun empty() = assertEquals(emptyList<ConnectionHistoryMark>(), ConnectionHistoryDisplay.symbols(emptyList()))
    @Test fun separatesGapsFromFailures() {
        assertEquals(listOf(ConnectionHistoryMark.RESPONSE, ConnectionHistoryMark.FAILURE,
            ConnectionHistoryMark.GAP, ConnectionHistoryMark.RESPONSE), ConnectionHistoryDisplay.symbols(listOf(
            Sample(1000, true, 12), Sample(91000, false, null), Sample(181001, true, 10))))
    }
    @Test fun keepsLastTwenty() {
        val samples = (1..25).map { Sample(it * 1000L, it > 5, null) }
        assertEquals(List(20) { ConnectionHistoryMark.RESPONSE }, ConnectionHistoryDisplay.symbols(samples))
    }
}
