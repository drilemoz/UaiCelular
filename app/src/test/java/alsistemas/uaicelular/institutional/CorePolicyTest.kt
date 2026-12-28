package alsistemas.uaicelular.institutional

import br.dev.alsistemas.core.CorePolicy
import org.junit.Assert.*
import org.junit.Test
import java.time.Instant

class CorePolicyTest {
    @Test fun firstOpening() { assertEquals(CorePolicy.Notice.WELCOME, CorePolicy.notice(false, "", "", "209", true)) }
    @Test fun repeatedOpening() { assertEquals(CorePolicy.Notice.NONE, CorePolicy.notice(true, "", "209", "209", true)) }
    @Test fun upgrade() { assertEquals(CorePolicy.Notice.UPDATE, CorePolicy.notice(true, "208", "208", "209", true)) }
    @Test fun repeatedUpgrade() { assertEquals(CorePolicy.Notice.NONE, CorePolicy.notice(true, "208", "209", "209", true)) }
    @Test fun disabledWelcome() { assertEquals(CorePolicy.Notice.NONE, CorePolicy.notice(false, "", "", "209", false)) }
    @Test fun links() {
        assertTrue(CorePolicy.safeHttps("https://alsistemas.vercel.app"))
        for (url in listOf("http://example.com", "javascript:alert(1)", "file:///tmp/a", "https://good@example.com", "https://example.com:1234", "https://example.com\\bad")) assertFalse(CorePolicy.safeHttps(url))
    }
    @Test fun frequency() { assertFalse(CorePolicy.due(1000, 1001)); assertTrue(CorePolicy.due(1000, 1000 + CorePolicy.DAY)); assertTrue(CorePolicy.due(1000, 999)) }
    @Test fun expired() { assertFalse(CorePolicy.inWindow("2026-01-01T00:00:00Z", "2026-02-01T00:00:00Z", Instant.parse("2026-02-01T00:00:00Z"))) }
    @Test fun validWindow() { assertTrue(CorePolicy.inWindow("2026-01-01T00:00:00Z", "2026-02-01T00:00:00Z", Instant.parse("2026-01-05T00:00:00Z"))) }
    @Test fun invalidDate() { assertFalse(CorePolicy.inWindow("bad", "2026-02-01T00:00:00Z", Instant.EPOCH)) }
    @Test fun pixChecksumAndKey() {
        val key = "test@example.invalid"
        fun field(id: String, value: String) = id + value.length.toString().padStart(2, '0') + value
        val prefix = field("00", "01") + field("26", field("00", "br.gov.bcb.pix") + field("01", key)) +
            field("52", "0000") + field("53", "986") + field("58", "BR") + field("59", "TEST") +
            field("60", "TEST") + field("62", field("05", "***")) + "6304"
        var crc = 0xffff
        for (byte in prefix.toByteArray(Charsets.US_ASCII)) {
            crc = crc xor ((byte.toInt() and 255) shl 8)
            repeat(8) { crc = ((crc shl 1) xor (if (crc and 0x8000 != 0) 0x1021 else 0)) and 0xffff }
        }
        val payload = prefix + crc.toString(16).padStart(4, '0')
        assertTrue(CorePolicy.validPixPayload(payload, key))
        assertFalse(CorePolicy.validPixPayload(payload, "wrong@example.invalid"))
        assertFalse(CorePolicy.validPixPayload(payload.dropLast(1) + if (payload.last() == '0') "1" else "0", key))
    }
    @Test fun invalidPix() { assertFalse(CorePolicy.validPixPayload("", "key")); assertFalse(CorePolicy.validPixPayload("key", "key")) }
}
