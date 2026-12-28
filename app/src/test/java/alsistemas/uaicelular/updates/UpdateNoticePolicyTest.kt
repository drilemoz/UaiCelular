package alsistemas.uaicelular.updates

import org.junit.Assert.*
import org.junit.Test

class UpdateNoticePolicyTest {
    @Test fun noBannerForInstalledOrOlder() {
        assertNull(UpdateNoticePolicy.visibleVersion(203, 203, 202))
    }
    @Test fun showsAvailableAndPreservesReadyVersion() {
        assertEquals(204L, UpdateNoticePolicy.visibleVersion(203, 204, 0))
        assertEquals(204L, UpdateNoticePolicy.visibleVersion(203, 205, 204))
        assertEquals(205L, UpdateNoticePolicy.visibleVersion(203, 205, 0))
    }
    @Test fun cancellationOnlySuppressesSameVersion() {
        assertFalse(UpdateNoticePolicy.allowAutomaticDownload(204, 204))
        assertTrue(UpdateNoticePolicy.allowAutomaticDownload(205, 204))
        assertTrue(UpdateNoticePolicy.allowAutomaticDownload(204, 0))
        assertEquals(120_000L, UpdateNoticePolicy.FOREGROUND_INTERVAL_MS)
    }
}
