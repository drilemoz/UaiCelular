package alsistemas.uaicelular.ui

import alsistemas.uaicelular.R

import android.app.Activity
import android.content.res.ColorStateList
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import alsistemas.uaicelular.core.SettingsStore

/** Estilo único das telas especializadas. Não executa nenhum comando ou permissão. */
internal class MonitorScreenSkin(private val activity: Activity) {
    private val mode = SettingsStore.theme(activity)
    private val systemDark = activity.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES
    private val night = AppearancePolicy.isDark(mode, systemDark)
    private val palette = DesignTokens.palette(mode, systemDark)
    val background: Int = palette.background
    val surface: Int = palette.surface
    val secondary: Int = palette.field
    val foreground: Int = palette.text
    val muted: Int = palette.muted
    val accent: Int = palette.primary
    val onAccent: Int = palette.onPrimary
    val warning: Int = palette.warning
    val critical: Int = palette.danger
    fun dp(value: Int) = (activity.resources.displayMetrics.density * value).toInt()
    fun rounded(color: Int, radius: Int = DesignTokens.CARD_RADIUS, outline: Boolean = false) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
        if (outline) setStroke(dp(1), palette.outline)
    }
    fun label(value: String, size: Float, emphasis: Boolean = false): TextView = TextView(activity).apply {
        text = value
        textSize = size
        setTextColor(if (emphasis) this@MonitorScreenSkin.foreground else muted)
        includeFontPadding = false
        typeface = Typeface.create(if (emphasis) "sans-serif-medium" else "sans-serif", Typeface.NORMAL)
    }
    fun button(value: String, primary: Boolean = false, onClick: () -> Unit): Button = Button(activity).apply {
        text = value
        isAllCaps = false
        textSize = 14f
        typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        minHeight = dp(48)
        minWidth = 0
        setTextColor(if (primary) palette.onPrimary else this@MonitorScreenSkin.foreground)
        background = android.graphics.drawable.RippleDrawable(
            ColorStateList.valueOf(if (primary) 0x22000000 else 0x22808080),
            rounded(if (primary) accent else secondary, DesignTokens.CONTROL_RADIUS, !primary), null
        )
        elevation = 0f
        stateListAnimator = null
        setOnClickListener { onClick() }
    }
    fun badge(value: String, good: Boolean): TextView = TextView(activity).apply {
        text = value
        textSize = 11.5f
        setTextColor(if (good) accent else warning)
        setTypeface(null, Typeface.BOLD)
        background = rounded(if (good) secondary else if (night) Color.rgb(63, 50, 37) else Color.rgb(255, 247, 234), 99)
        setPadding(dp(12), dp(7), dp(12), dp(7))
    }
    fun header(icon: Int, title: String, description: String, onBack: () -> Unit): LinearLayout =
        LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            val back = ImageView(activity).apply {
                setImageResource(R.drawable.ic_back)
                imageTintList = ColorStateList.valueOf(this@MonitorScreenSkin.foreground)
                background = android.graphics.drawable.RippleDrawable(
                    ColorStateList.valueOf(0x22808080), rounded(secondary, DesignTokens.CONTROL_RADIUS), null
                )
                scaleType = ImageView.ScaleType.CENTER_INSIDE
                setPadding(dp(12), dp(12), dp(12), dp(12))
                isClickable = true
                isFocusable = true
                contentDescription = "Voltar"
                setOnClickListener { onBack() }
            }
            addView(back, LinearLayout.LayoutParams(dp(48), dp(48)))
            val symbol = ImageView(activity).apply {
                setImageResource(icon)
                imageTintList = ColorStateList.valueOf(accent)
                background = rounded(palette.primaryContainer, DesignTokens.TILE_RADIUS)
                scaleType = ImageView.ScaleType.CENTER_INSIDE
                setPadding(dp(12), dp(12), dp(12), dp(12))
                contentDescription = null
            }
            if (ToolLayoutPolicy.showHeaderSymbol(activity.resources.configuration.screenWidthDp,
                    activity.resources.configuration.fontScale)) {
                addView(symbol, LinearLayout.LayoutParams(dp(48), dp(48)).apply { marginStart = dp(9) })
            }
            val words = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(12), 0, 0, 0)
                addView(label(title, 22f, true))
                if (description.isNotBlank()) addView(label(description, 12f).apply {
                    setPadding(0, dp(4), 0, 0)
                })
            }
            addView(words, LinearLayout.LayoutParams(0, -2, 1f))
        }
    fun card(): LinearLayout = LinearLayout(activity).apply {
        orientation = LinearLayout.VERTICAL
        background = rounded(surface, DesignTokens.CARD_RADIUS, true)
        setPadding(dp(15), dp(14), dp(15), dp(14))
    }
    fun applyWindow() {
        activity.window.statusBarColor = background
        activity.window.navigationBarColor = background
        @Suppress("DEPRECATION")
        activity.window.decorView.systemUiVisibility = if (night) 0 else
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
    }
}
