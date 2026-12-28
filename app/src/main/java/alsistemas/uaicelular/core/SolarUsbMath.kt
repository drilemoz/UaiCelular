package alsistemas.uaicelular.core

/** Leituras informadas pelo usuário do conversor USB, não medição pelo Android.
 * Não cria energia a partir de amostras soltas: Wh exige duração declarada.
 */
internal data class SolarUsbReading(
    val panelVoltageV: Double,
    val usbVoltageV: Double,
    val usbCurrentA: Double,
    val sustainedMinutes: Int
) {
    init {
        require(panelVoltageV.isFinite() && panelVoltageV in 0.0..36.0) { "Entrada de 0 a 36 V." }
        require(usbVoltageV.isFinite() && usbVoltageV in 4.5..5.5) { "USB de 4,5 a 5,5 V." }
        require(usbCurrentA.isFinite() && usbCurrentA in 0.0..5.0) { "Corrente de 0 a 5 A." }
        require(sustainedMinutes in 0..240) { "Período de 0 a 240 minutos." }
    }
    val powerW: Double get() = usbVoltageV * usbCurrentA
    /** Estimativa baseada na hipótese explícita de potência mantida no período. */
    val estimatedWh: Double get() = powerW * sustainedMinutes / 60.0
}
