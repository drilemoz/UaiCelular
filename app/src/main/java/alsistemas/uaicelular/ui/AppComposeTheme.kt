package alsistemas.uaicelular.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/** Paleta visual compartilhada; nenhuma preferência ou ação é alterada aqui. */
internal fun appComposeColorScheme(dark: Boolean, amoled: Boolean = false): ColorScheme {
    return if (dark || amoled) darkColorScheme(
        primary = Color(0xFFD2BBFF), onPrimary = Color(0xFF38205D),
        primaryContainer = Color(0xFF392A53), onPrimaryContainer = Color(0xFFF0E5FF),
        secondary = Color(0xFFCFC0E2), onSecondary = Color(0xFF352944),
        secondaryContainer = Color(0xFF40344F), onSecondaryContainer = Color(0xFFF0E2FF),
        tertiary = Color(0xFF9FE0CA), onTertiary = Color(0xFF10382C),
        tertiaryContainer = Color(0xFF254B40), onTertiaryContainer = Color(0xFFC3F4E3),
        background = if (amoled) Color.Black else Color(0xFF201D27),
        onBackground = Color(0xFFF2EDF7),
        surface = if (amoled) Color.Black else Color(0xFF201D27),
        onSurface = Color(0xFFF2EDF7),
        surfaceVariant = Color(0xFF41394B), onSurfaceVariant = Color(0xFFCFC3DD),
        surfaceDim = if (amoled) Color.Black else Color(0xFF191620),
        surfaceBright = if (amoled) Color(0xFF242127) else Color(0xFF3B3545),
        surfaceContainerLowest = if (amoled) Color.Black else Color(0xFF141119),
        surfaceContainerLow = if (amoled) Color(0xFF101014) else Color(0xFF25212D),
        surfaceContainer = if (amoled) Color(0xFF161419) else Color(0xFF2B2634),
        surfaceContainerHigh = if (amoled) Color(0xFF1D1A21) else Color(0xFF322C3C),
        surfaceContainerHighest = if (amoled) Color(0xFF26222B) else Color(0xFF3A3345),
        outline = Color(0xFFA99CB7), outlineVariant = Color(0xFF554B61),
        error = Color(0xFFFFB4AB), onError = Color(0xFF690005),
        errorContainer = Color(0xFF852323), onErrorContainer = Color(0xFFFFDAD6),
        inverseSurface = Color(0xFFF2EDF7), inverseOnSurface = Color(0xFF312A3A),
        inversePrimary = Color(0xFF6540A8), surfaceTint = Color(0xFFD2BBFF),
        scrim = Color.Black
    ) else lightColorScheme(
        primary = Color(0xFF6540A8), onPrimary = Color.White,
        primaryContainer = Color(0xFFECE1FF), onPrimaryContainer = Color(0xFF31165C),
        secondary = Color(0xFF615074), onSecondary = Color.White,
        secondaryContainer = Color(0xFFE9DDF9), onSecondaryContainer = Color(0xFF352944),
        tertiary = Color(0xFF246849), onTertiary = Color.White,
        tertiaryContainer = Color(0xFFD5EFDF), onTertiaryContainer = Color(0xFF153D2B),
        background = Color(0xFFF9F6FC), onBackground = Color(0xFF241B30),
        surface = Color(0xFFF9F6FC), onSurface = Color(0xFF241B30),
        surfaceVariant = Color(0xFFE9E4EF), onSurfaceVariant = Color(0xFF62596D),
        surfaceDim = Color(0xFFDED7E5), surfaceBright = Color(0xFFF9F6FC),
        surfaceContainerLowest = Color.White, surfaceContainerLow = Color(0xFFF5F0F9),
        surfaceContainer = Color(0xFFF0EAF5), surfaceContainerHigh = Color(0xFFEAE3F0),
        surfaceContainerHighest = Color(0xFFE4DCEB),
        outline = Color(0xFF786B86), outlineVariant = Color(0xFFCEC3D9),
        error = Color(0xFFA83232), onError = Color.White,
        errorContainer = Color(0xFFFCE0DC), onErrorContainer = Color(0xFF852323),
        inverseSurface = Color(0xFF312A3A), inverseOnSurface = Color(0xFFF2EDF7),
        inversePrimary = Color(0xFFD2BBFF), surfaceTint = Color(0xFF6540A8),
        scrim = Color.Black
    )
}

/** Formas padrão compartilhadas pelos dois hosts Compose e pelos tokens nativos. */
internal val appComposeShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(DesignTokens.CONTROL_RADIUS.dp),
    large = RoundedCornerShape(DesignTokens.CARD_RADIUS.dp),
    extraLarge = RoundedCornerShape(28.dp)
)
