package alsistemas.uaicelular.ui

import android.app.Activity
import android.content.res.Configuration
import alsistemas.uaicelular.core.SettingsStore

/** Resolves the same semantic palette for standalone screens, including AMOLED. */
internal fun Activity.toolPalette(): DesignPalette = DesignTokens.palette(
    SettingsStore.theme(this),
    resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES
)
