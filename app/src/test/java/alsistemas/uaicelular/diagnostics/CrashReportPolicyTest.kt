package alsistemas.uaicelular.diagnostics

import org.junit.Assert.*
import org.junit.Test

class CrashReportPolicyTest {
    @Test fun recoveryRequiresUnacknowledgedReportFromCurrentVersion() {
        assertTrue(CrashReportPolicy.needsRecovery("202", "202", "id1", null))
        assertFalse(CrashReportPolicy.needsRecovery("202", "202", "id1", "id1"))
        assertTrue(CrashReportPolicy.needsRecovery("202", "202", "id2", "id1"))
        assertFalse(CrashReportPolicy.needsRecovery("202", "201", "id1", null))
        assertFalse(CrashReportPolicy.needsRecovery("202", null, null, null))
    }

    @Test fun noticePersistsIndependentlyOfRecoveryAcknowledgment() {
        assertTrue(CrashReportPolicy.shouldShowNotice("id1", null))
        assertFalse(CrashReportPolicy.shouldShowNotice("id1", "id1"))
        assertTrue(CrashReportPolicy.shouldShowNotice("id2", "id1"))
        assertFalse(CrashReportPolicy.shouldShowNotice(null, "id1"))
        assertFalse(CrashReportPolicy.shouldShowNotice("", null))
    }

    @Test fun exportNameIsDeterministicAndRejectsTraversal() {
        val id = "1234567890-12345678-1234-1234-1234-123456789abc.txt"
        assertEquals("Uai-Celular-erro-$id", CrashReportPolicy.exportName(id))
        assertTrue(runCatching { CrashReportPolicy.exportName("../secret.txt") }.isFailure)
    }

    @Test fun reportExcludesMessagesAndBoundsFramesAndCauses() {
        val secret = "SMS segredo chave IP 192.168.0.1"
        var error: Throwable = IllegalArgumentException(secret)
        repeat(9) { error = IllegalStateException(secret, error) }
        error.stackTrace = Array(100) { StackTraceElement("Example", "method$it", secret, it) }
        val report = CrashReportPolicy.describe(error)
        assertFalse(report.contains(secret))
        assertTrue(report.contains("IllegalStateException"))
        assertTrue(report.contains("Example.method0:0"))
        assertFalse(report.contains("Example.method24:"))
        assertTrue(report.lineSequence().count { it == "Causa:" } < CrashReportPolicy.MAX_CAUSES)
        assertTrue(report.length <= CrashReportPolicy.MAX_FILE_BYTES / 4)
    }
}
