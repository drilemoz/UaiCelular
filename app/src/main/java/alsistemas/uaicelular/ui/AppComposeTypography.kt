package alsistemas.uaicelular.ui

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** Hierarquia visual compartilhada. Unidades sp respeitam a escala de fonte do Android. */
private fun appText(size: Int, line: Int, weight: FontWeight, tracking: Double = 0.0): TextStyle =
    TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = weight,
        fontSize = size.sp, lineHeight = line.sp, letterSpacing = tracking.sp)

internal val appComposeTypography = Typography(
    displayLarge = appText(54, 64, FontWeight.Bold, -0.6),
    displayMedium = appText(44, 54, FontWeight.Bold, -0.4),
    displaySmall = appText(36, 44, FontWeight.SemiBold, -0.2),
    headlineLarge = appText(32, 40, FontWeight.SemiBold, -0.3),
    headlineMedium = appText(28, 36, FontWeight.SemiBold, -0.2),
    headlineSmall = appText(24, 32, FontWeight.SemiBold),
    titleLarge = appText(21, 29, FontWeight.SemiBold),
    titleMedium = appText(16, 24, FontWeight.SemiBold),
    titleSmall = appText(14, 20, FontWeight.Medium),
    bodyLarge = appText(16, 24, FontWeight.Normal),
    bodyMedium = appText(14, 22, FontWeight.Normal),
    bodySmall = appText(13, 20, FontWeight.Normal),
    labelLarge = appText(14, 20, FontWeight.Medium, 0.1),
    labelMedium = appText(13, 19, FontWeight.Medium, 0.15),
    labelSmall = appText(12, 18, FontWeight.Medium, 0.2)
)
