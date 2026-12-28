package alsistemas.uaicelular.core

import kotlin.math.abs
import kotlin.math.ceil

/** Estimativas conservadoras baseadas na variação OBSERVADA do percentual.
 *  Não traduz corrente da bateria em potência do painel solar nem assume capacidade nominal.
 */
internal object BatterySessionMath {
    const val MAX_GAP_MS = 120_000L
    const val MIN_DURATION_MS = 10 * 60_000L
    // Um aparelho desconectado pode informar CHARGING por um instante na transição.
    // Nunca classificar uma leitura sem estado válido como carga ou descarga.
    fun mode(status: Int, plugged: Int): String = when {
        status !in 2..5 || plugged < 0 -> "UNKNOWN"
        plugged == 0 && status != 5 -> "DISCHARGE"
        plugged > 0 && status == 2 -> "CHARGE"
        status == 3 -> "DISCHARGE"
        else -> "UNKNOWN"
    }

    fun canBegin(mode: String, percent: Int): Boolean =
        (mode == "CHARGE" && percent in 0..99) || (mode == "DISCHARGE" && percent in 1..100)

    fun shouldClose(previousMode: String, mode: String, sourceChanged: Boolean, reset: Boolean): Boolean =
        reset || mode != previousMode || mode == "UNKNOWN" || sourceChanged

    fun forecastMinutes(mode: String, startPercent: Int, endPercent: Int, observedMs: Long): Long? {
        if (mode !in setOf("CHARGE", "DISCHARGE") ||
            startPercent !in 0..100 || endPercent !in 0..100 ||
            observedMs < MIN_DURATION_MS) return null
        val delta = if (mode == "CHARGE") endPercent - startPercent else startPercent - endPercent
        if (delta < 2) return null
        val ratePerHour = delta.toDouble() * 3_600_000.0 / observedMs
        if (!ratePerHour.isFinite() || ratePerHour !in 0.25..40.0) return null
        val remaining = if (mode == "CHARGE") 100 - endPercent else endPercent
        if (remaining <= 0) return 0L
        return ceil(remaining * 60.0 / ratePerHour).toLong().takeIf { it in 1..10_080L }
    }

    fun validInterval(mode: String, before: String, after: String, elapsedMs: Long, wallMs: Long): Long =
        if (mode == before && before == after && elapsedMs in 1..MAX_GAP_MS &&
            wallMs > 0 && abs(elapsedMs - wallMs) <= 10_000L) elapsedMs else 0L
}
