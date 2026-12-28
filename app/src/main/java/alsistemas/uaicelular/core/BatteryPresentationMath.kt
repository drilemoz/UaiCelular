package alsistemas.uaicelular.core

import java.util.Locale
import kotlin.math.abs

/**
 * Regras de apresentação: não alteram a telemetria armazenada.
 * A interface pode ajustar o sinal visual quando o estado da bateria
 * indica descarga, mas o valor bruto continua disponível no diagnóstico.
 */
internal object BatteryPresentationMath {
    fun visualCurrentMa(currentMa: Double?, statusCode: Int? = null, kind: String? = null): Double? {
        if (currentMa == null || !currentMa.isFinite()) return null
        return if (isDischarging(statusCode, kind) && currentMa > 0.0) -currentMa else currentMa
    }

    fun visualPowerW(voltageMv: Int, currentMa: Double?, statusCode: Int? = null, kind: String? = null): Double? =
        BatteryCurrentMath.batteryPowerWatts(voltageMv, visualCurrentMa(currentMa, statusCode, kind))

    fun directionLabel(currentMa: Double?, statusCode: Int? = null, kind: String? = null): String = when {
        visualCurrentMa(currentMa, statusCode, kind) == null -> "Sem leitura"
        abs(visualCurrentMa(currentMa, statusCode, kind) ?: 0.0) < 0.0001 -> "Fluxo líquido próximo de zero"
        (visualCurrentMa(currentMa, statusCode, kind) ?: 0.0) < 0.0 -> "Saída líquida da bateria"
        else -> "Entrada líquida na bateria"
    }

    fun sourceLabel(source: String): String = when (source) {
        "NOW" -> "Instantânea"
        "AVERAGE" -> "Média Android"
        "COUNTER" -> "Contador"
        else -> "Sem leitura"
    }

    fun isVisuallyAdjusted(currentMa: Double?, statusCode: Int? = null, kind: String? = null): Boolean {
        if (currentMa == null || !currentMa.isFinite()) return false
        return isDischarging(statusCode, kind) && currentMa > 0.0
    }

    fun currentText(currentMa: Double?, statusCode: Int? = null, kind: String? = null): String =
        signedText(visualCurrentMa(currentMa, statusCode, kind), 0, "mA")

    fun powerText(voltageMv: Int, currentMa: Double?, statusCode: Int? = null, kind: String? = null): String =
        signedText(visualPowerW(voltageMv, currentMa, statusCode, kind), 2, "W")

    /** Zero arredondado não tem direção; ausência não é zero. Preserva o sinal medido. */
    fun signedText(value: Double?, decimals: Int, unit: String): String {
        if (value == null || !value.isFinite()) return "—"
        val magnitude = ("%.${decimals}f").format(Locale.getDefault(), abs(value))
        val zero = magnitude.none { it.isDigit() && it.digitToInt() != 0 }
        val sign = if (zero) "" else if (value > 0) "+" else "-"
        return "$sign$magnitude $unit"
    }

    private fun isDischarging(statusCode: Int?, kind: String?): Boolean =
        statusCode == 3 || kind == "DISCHARGE"
}
