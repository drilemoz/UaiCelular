package alsistemas.uaicelular.updates

import org.junit.Assert.*
import org.junit.Test

class ReleasePagePolicyTest {
    @Test fun normalResponseUsesOneRequest() {
        val requests = mutableListOf<Pair<Int, Int>>()
        val found = mutableListOf<Int>()
        ReleasePagePolicy().scan({ page, size ->
            requests.add(page to size)
            (0 until size).toList()
        }, { found.addAll(it) })
        assertEquals(listOf(1 to 30), requests)
        assertEquals((0 until 30).toList(), found)
    }

    @Test fun oversizedPageRetriesSameOffsetAndKeepsAllThirty() {
        val policy = ReleasePagePolicy()
        val requests = mutableListOf<Pair<Int, Int>>()
        val found = mutableListOf<Int>()
        policy.scan({ page, size ->
            requests.add(page to size)
            if (size == 30 || (size == 10 && page == 2)) throw ReleaseResponseTooLarge()
            ((page - 1) * size until page * size).toList()
        }, { found.addAll(it) })
        assertEquals(listOf(1 to 30, 1 to 10, 2 to 10, 3 to 5, 4 to 5, 5 to 5, 6 to 5), requests)
        assertEquals((0 until 30).toList(), found)
        val reused = mutableListOf<Int>()
        policy.scan({ _, size -> reused.add(size); emptyList<Int>() }, {})
        assertEquals(listOf(5), reused)
    }

    @Test fun shortPageEndsScan() {
        var requests = 0
        val found = mutableListOf<Int>()
        ReleasePagePolicy().scan({ _, _ -> requests++; listOf(1, 2) }, { found.addAll(it) })
        assertEquals(1, requests)
        assertEquals(listOf(1, 2), found)
    }

    @Test fun individualOversizedReleaseFailsRatherThanSkipping() {
        val sizes = mutableListOf<Int>()
        try {
            ReleasePagePolicy().scan<Int>({ _, size -> sizes.add(size); throw ReleaseResponseTooLarge() }, {})
            fail("Expected size limit")
        } catch (_: ReleaseResponseTooLarge) {
            assertEquals(listOf(30, 10, 5, 1), sizes)
        }
    }

    @Test fun networkErrorDoesNotTriggerPaginationRetry() {
        var requests = 0
        try {
            ReleasePagePolicy().scan<Int>({ _, _ -> requests++; throw java.io.IOException("offline") }, {})
            fail("Expected network failure")
        } catch (_: java.io.IOException) {
            assertEquals(1, requests)
        }
    }

    @Test fun limitsRemainFiniteAndSeparate() {
        assertEquals(4 * 1024 * 1024, ReleasePagePolicy.MAX_LIST_BYTES)
        assertEquals(1024 * 1024, ReleasePagePolicy.MAX_MANIFEST_BYTES)
    }
}
