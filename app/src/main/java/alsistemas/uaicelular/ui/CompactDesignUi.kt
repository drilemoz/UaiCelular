package alsistemas.uaicelular.ui

import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import alsistemas.uaicelular.R

/** Componentes de apresentação, sem chamadas de rede nem alterações de permissões.
 * Três colunas só onde cabem títulos curtos, com adaptação à fonte ampliada.
 */
internal object CompactDesignPolicy {
    fun columns(widthDp: Int, fontScale: Float): Int = when {
        fontScale > 1.60f || widthDp < 320 -> 1
        fontScale > 1.20f || widthDp < 360 -> 2
        widthDp >= 600 -> 4
        else -> 3
    }
}

internal fun MainActivity.compactColumns(): Int =
    CompactDesignPolicy.columns(resources.configuration.screenWidthDp, resources.configuration.fontScale)

/** Atalho grande o bastante para toque e com rótulo acessível completo. */
internal fun MainActivity.compactActionTile(
    icon: Int, title: String, detail: String = "", selected: Boolean = false, showDetail: Boolean = false, onClick: () -> Unit
): LinearLayout = LinearLayout(this).apply {
    orientation = LinearLayout.VERTICAL
    gravity = Gravity.CENTER
    minimumHeight = dp(if (showDetail) 112 else if (resources.configuration.fontScale > 1.20f) 96 else 76)
    background = touchShape(if (selected) highlight else surface, DesignTokens.TILE_RADIUS, !selected)
    setPadding(dp(7), dp(11), dp(7), dp(10))
    isClickable = true
    isFocusable = true
    contentDescription = listOf(title, detail).filter { it.isNotBlank() }.joinToString(". ")
    setOnClickListener { onClick() }
    addView(vectorIcon(icon, 24, if (selected) highlightText else highlight),
        LinearLayout.LayoutParams(dp(24), dp(24)).apply { gravity = Gravity.CENTER_HORIZONTAL })
    addView(label(title, 12f, strong = true).apply {
        gravity = Gravity.CENTER
        maxLines = if (showDetail) Int.MAX_VALUE else AppearancePolicy.actionLabelLines(resources.configuration.fontScale)
        // Permitir quebra de linha em vez de esconder o título em telas estreitas.
        ellipsize = null
        includeFontPadding = false
        setTextColor(if (selected) highlightText else ink)
        setPadding(dp(2), dp(5), dp(2), 0)
    })
    if (showDetail && detail.isNotBlank()) addView(label(detail, 11f, muted = true).apply {
        gravity = Gravity.CENTER
        setTextColor(if (selected) highlightText else dim)
        setPadding(dp(2), dp(4), dp(2), 0)
    })
}

/** Grade adaptativa; por padrão mantém as colunas também na última linha. */
internal fun MainActivity.compactActionGrid(
    parent: LinearLayout, tiles: List<LinearLayout>, preferredColumns: Int = compactColumns(),
    fillLastRow: Boolean = false
) {
    val columns = preferredColumns.coerceIn(1, 4)
    tiles.chunked(columns).forEachIndexed { rowIndex, chunk ->
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val rowColumns = if (fillLastRow) chunk.size else columns
        repeat(rowColumns) { index ->
            val item = chunk.getOrNull(index) ?: View(this)
            row.addView(item, LinearLayout.LayoutParams(0, -2, 1f).apply {
                if (index != rowColumns - 1) rightMargin = dp(7)
            })
        }
        parent.addView(row)
        if (rowIndex < (tiles.size - 1) / columns) sectionGap(parent, 7)
    }
}

internal fun MainActivity.compactSectionTitle(title: String, trailing: String = ""): LinearLayout =
    LinearLayout(this).apply {
        gravity = Gravity.CENTER_VERTICAL
        orientation = LinearLayout.HORIZONTAL
        addView(label(title, 16f, strong = true).apply {
            maxLines = 2
            setPadding(0, 0, 0, 0)
        }, LinearLayout.LayoutParams(0, -2, 1f))
        if (trailing.isNotBlank()) addView(label(trailing, 11f, muted = true).apply {
            maxLines = 1
            setPadding(dp(5), 0, 0, 0)
        })
    }

internal fun MainActivity.compactDivider(parent: LinearLayout, insetDp: Int = 0) {
    parent.addView(View(this).apply { setBackgroundColor(lineColor) },
        LinearLayout.LayoutParams(-1, dp(1)).apply { leftMargin = dp(insetDp) })
}
