package alsistemas.uaicelular.ui

import alsistemas.uaicelular.core.ConnectionHealthMath

internal enum class ConnectionHistoryMark { RESPONSE, FAILURE, GAP }

/** Somente apresentação; não altera nem reclassifica as amostras persistidas. */
internal object ConnectionHistoryDisplay {
    fun symbols(samples: List<ConnectionHealthMath.Sample>): List<ConnectionHistoryMark> {
        val recent = samples.takeLast(20)
        val result = mutableListOf<ConnectionHistoryMark>()
        recent.forEachIndexed { index, sample ->
            if (index > 0 && sample.atMs - recent[index - 1].atMs > ConnectionHealthMath.MISSING_SAMPLE_AFTER_MS) {
                result.add(ConnectionHistoryMark.GAP)
            }
            result.add(if (sample.succeeded) ConnectionHistoryMark.RESPONSE else ConnectionHistoryMark.FAILURE)
        }
        return result
    }
}
