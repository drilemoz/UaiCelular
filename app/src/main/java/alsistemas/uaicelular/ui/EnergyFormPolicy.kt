package alsistemas.uaicelular.ui

/** Validação de entrada, sem modificar as regras de armazenamento. */
internal object EnergyFormPolicy {
    fun distinctSessions(first: Int, second: Int, count: Int): Boolean =
        first in 0 until count && second in 0 until count && first != second
    fun integer(text: String, range: IntRange): Int? = text.trim().toIntOrNull()?.takeIf { it in range }
    fun decimal(text: String, range: ClosedFloatingPointRange<Double>): Double? =
        text.trim().replace(',', '.').toDoubleOrNull()?.takeIf { it.isFinite() && it in range }
}
