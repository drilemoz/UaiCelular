package alsistemas.uaicelular.ui

import android.content.res.ColorStateList
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ProgressBar
import alsistemas.uaicelular.R

/** Cartão único de bateria. A fonte aparece somente quando o Android a identifica. */
internal fun MainActivity.batteryHero(
    level: Int, status: String, source: String?, charging: Boolean, forecast: String?
): LinearLayout = panel(16).apply {
    addView(label("NÍVEL DA BATERIA", 11f, strong = true, muted = true))
    val top = LinearLayout(this@batteryHero).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    val main = LinearLayout(this@batteryHero).apply { orientation = LinearLayout.VERTICAL }
    main.addView(label(if (level in 0..100) "$level%" else "—", 38f, strong = true).apply {
        setPadding(0, 0, 0, 0)
        contentDescription = if (level in 0..100) "Nível da bateria: $level por cento" else "Nível da bateria indisponível"
    })
    val statusAndSource = listOfNotNull(status, source).joinToString(" · ")
    main.addView(label(statusAndSource, 12.5f, muted = true).apply { setPadding(0, dp(2), 0, 0) })
    top.addView(main, LinearLayout.LayoutParams(0, -2, 1f))
    val icon = vectorIcon(if (charging) R.drawable.ic_battery_charging else R.drawable.ic_battery, 30, highlight)
    val iconBox = LinearLayout(this@batteryHero).apply {
        gravity = Gravity.CENTER
        background = shape(fieldColor, 16)
        addView(icon, LinearLayout.LayoutParams(dp(30), dp(30)))
    }
    top.addView(iconBox, LinearLayout.LayoutParams(dp(54), dp(54)))
    addView(top)
    if (level in 0..100) {
        val bar = ProgressBar(this@batteryHero, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            progress = level
            progressTintList = ColorStateList.valueOf(highlight)
            progressBackgroundTintList = ColorStateList.valueOf(lineColor)
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        }
        addView(bar, LinearLayout.LayoutParams(-1, dp(10)).apply { topMargin = dp(12) })
    }
    if (forecast != null) {
        sectionGap(this, 10)
        addView(label(forecast, 14f, strong = true).apply {
            background = shape(fieldColor, 12)
            setPadding(dp(12), dp(10), dp(12), dp(10))
        })
    }
    sectionGap(this, 12)
    compactDivider(this)
    sectionGap(this, 10)
    addView(label("Medições elétricas", 14f, strong = true))
}

/** Métricas em superfícies internas. Quebram linha com fonte grande em vez de cortar valores. */
internal fun MainActivity.batteryQuickMetric(heading: String, value: String): LinearLayout =
    LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = shape(fieldColor, 12)
        setPadding(dp(9), dp(10), dp(9), dp(10))
        addView(label(heading, 12f, muted = true).apply { setPadding(0, 0, 0, 0) })
        addView(label(value, 18f, strong = true).apply { setPadding(0, dp(2), 0, 0) })
    }

/** Uma a três colunas conforme espaço e escala de fonte. */
internal fun MainActivity.batteryMetricGrid(parent: LinearLayout, items: List<LinearLayout>) {
    val columns = BatteryDashboardPolicy.metricColumns(
        resources.configuration.screenWidthDp, resources.configuration.fontScale
    )
    items.chunked(columns).forEachIndexed { index, chunk ->
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        repeat(chunk.size) { column ->
            row.addView(chunk[column], LinearLayout.LayoutParams(0, -2, 1f).apply {
                if (column < chunk.lastIndex) rightMargin = dp(7)
            })
        }
        parent.addView(row)
        if (index < (items.size - 1) / columns) sectionGap(parent, 6)
    }
}

internal fun MainActivity.batteryInlineAction(
    icon: Int, title: String, detail: String = "", onClick: () -> Unit
): LinearLayout = LinearLayout(this).apply {
    orientation = LinearLayout.HORIZONTAL
    gravity = Gravity.CENTER_VERTICAL
    minimumHeight = dp(49)
    isClickable = true
    isFocusable = true
    background = touchShape(fieldColor, 12)
    contentDescription = listOf(title, detail).filter { it.isNotBlank() }.joinToString(". ")
    setOnClickListener { onClick() }
    setPadding(dp(10), dp(6), dp(9), dp(6))
    addView(vectorIcon(icon, 18, highlight), LinearLayout.LayoutParams(dp(19), dp(19)))
    val texts = LinearLayout(this@batteryInlineAction).apply { orientation = LinearLayout.VERTICAL }
    texts.addView(label(title, 12.5f, strong = true).apply { setPadding(0, 0, 0, 0) })
    if (detail.isNotBlank()) texts.addView(label(detail, 10.5f, muted = true).apply {
        setPadding(0, dp(2), 0, 0)
        maxLines = Int.MAX_VALUE
    })
    addView(texts, LinearLayout.LayoutParams(0, -2, 1f).apply { leftMargin = dp(9) })
    addView(label("›", 18f, muted = true).apply { setPadding(0, 0, 0, 0) })
}

/** Uma lista com separadores, em vez de um grande cartão individual para cada sessão. */
internal fun MainActivity.batterySessionListRow(
    parent: LinearLayout, icon: Int, title: String, summary: String,
    onClick: () -> Unit
) {
    val row = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        minimumHeight = dp(57)
        background = touchShape(surface, 12)
        setPadding(dp(8), dp(10), dp(8), dp(10))
        isClickable = true
        isFocusable = true
        contentDescription = "$title. $summary"
        setOnClickListener { onClick() }
    }
    row.addView(vectorIcon(icon, 19, highlight), LinearLayout.LayoutParams(dp(20), dp(20)))
    val column = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    column.addView(label(title, 14f, strong = true).apply {
        setPadding(0, 0, 0, 0)
        maxLines = Int.MAX_VALUE
    })
    column.addView(label(summary, 12f, muted = true).apply {
        setPadding(0, dp(3), 0, 0)
        maxLines = Int.MAX_VALUE
    })
    row.addView(column, LinearLayout.LayoutParams(0, -2, 1f).apply { leftMargin = dp(9) })
    row.addView(label("›", 17f, muted = true).apply { setPadding(0, 0, 0, 0) })
    if (parent.childCount > 0) compactDivider(parent)
    parent.addView(row)
}

internal fun MainActivity.batteryKeyValue(labelText: String, value: String): LinearLayout = LinearLayout(this).apply {
    gravity = Gravity.CENTER_VERTICAL
    orientation = LinearLayout.HORIZONTAL
    minimumHeight = dp(34)
    addView(label(labelText, 11.5f, muted = true).apply {
        setPadding(0, dp(3), dp(6), dp(3))
    }, LinearLayout.LayoutParams(0, -2, 1f))
    addView(label(value, 12.5f, strong = true).apply {
        setPadding(0, dp(3), 0, dp(3))
    })
}
