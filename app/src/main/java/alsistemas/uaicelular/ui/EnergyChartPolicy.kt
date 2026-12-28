package alsistemas.uaicelular.ui

/** Apenas escala visual: não modifica amostras nem interpola lacunas. */
internal object EnergyChartPolicy {
    /** Espaço adicional para eixos com fontes ampliadas, sem alterar a escala dos dados. */
    fun chartHeightDp(fontScale: Float): Int =
        (216f + 108f * (fontScale - 1f).coerceIn(0f, 1.4f)).toInt()

    fun isZeroReference(metric: String, low: Double, high: Double, ratio: Float): Boolean {
        if (metric != "ma" || low > 0.0 || high < 0.0 || high <= low) return false
        val zeroRatio = (-low / (high - low)).toFloat()
        return kotlin.math.abs(ratio - zeroRatio) <= 0.00001f
    }

    fun bounds(metric: String, min: Double, max: Double, pad: Double): Pair<Double, Double> = when (metric) {
        "ma" -> minOf(0.0, min - pad) to maxOf(0.0, max + pad)
        "percent" -> (min - pad).coerceAtLeast(0.0) to (max + pad).coerceAtMost(100.0)
        else -> (min - pad) to (max + pad)
    }

    fun tickRatios(metric: String, low: Double, high: Double): List<Float> {
        val base = listOf(0f, .25f, .5f, .75f, 1f)
        if (metric != "ma" || low >= 0 || high <= 0) return base
        val zero = (-low / (high - low)).toFloat()
        // Mantém o zero e remove marcas vizinhas para evitar sobreposição.
        return (base.filter { kotlin.math.abs(it - zero) > .14f } + zero).sorted()
    }
}
