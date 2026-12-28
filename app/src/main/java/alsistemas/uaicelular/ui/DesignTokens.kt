package alsistemas.uaicelular.ui

/** Papéis semânticos nativos alinhados à paleta Material 3; sem dependência Android. */
internal data class DesignPalette(
    val background: Int, val surface: Int, val field: Int, val text: Int,
    val muted: Int, val primary: Int, val onPrimary: Int, val outline: Int,
    val secondary: Int, val primaryContainer: Int, val warning: Int, val danger: Int
)

internal object DesignTokens {
    const val CARD_RADIUS = 24
    const val CONTROL_RADIUS = 16
    const val TILE_RADIUS = 20
    private fun color(rgb: Int): Int = rgb or (0xFF shl 24)
    private val light = DesignPalette(
        color(0xF9F6FC), color(0xFFFFFF), color(0xE9E4EF), color(0x241B30),
        color(0x62596D), color(0x6540A8), color(0xFFFFFF), color(0xCEC3D9),
        color(0x615074), color(0xECE1FF), color(0x81510D), color(0xA83232)
    )
    private val dark = DesignPalette(
        color(0x201D27), color(0x25212D), color(0x41394B), color(0xF2EDF7),
        color(0xCFC3DD), color(0xD2BBFF), color(0x38205D), color(0x554B61),
        color(0xCFC0E2), color(0x392A53), color(0xF3C477), color(0xFFB4AB)
    )
    private val amoled = dark.copy(
        background = color(0x000000), surface = color(0x101014),
        field = color(0x26222B)
    )
    fun palette(mode: String, systemDark: Boolean): DesignPalette = when {
        AppearancePolicy.isAmoled(mode) -> amoled
        AppearancePolicy.isDark(mode, systemDark) -> dark
        else -> light
    }
}
