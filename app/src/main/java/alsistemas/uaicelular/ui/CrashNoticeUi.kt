package alsistemas.uaicelular.ui

import android.content.Intent
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import alsistemas.uaicelular.diagnostics.CrashExport
import alsistemas.uaicelular.diagnostics.CrashJournal

internal fun MainActivity.createCrashNoticeHost(root: LinearLayout) = LinearLayout(this).apply {
    orientation = LinearLayout.VERTICAL
    root.addView(this, LinearLayout.LayoutParams(-1, -2))
}

/** Aviso independente do Compose: não interfere na navegação nem na recuperação. */
internal fun MainActivity.attachCrashNotice(root: LinearLayout) {
    val snapshot = CrashJournal.pendingNotice(this) ?: return
    val padding = (12 * resources.displayMetrics.density).toInt()
    val card = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(padding, padding / 2, padding, padding / 2)
        setBackgroundColor(surface)
    }
    val title = TextView(this).apply {
        text = "Falha anterior registrada"
        setTextColor(ink)
        textSize = 15f
        setTypeface(typeface, android.graphics.Typeface.BOLD)
    }
    val version = snapshot.text.lineSequence().firstOrNull()?.removePrefix("Versão: ").orEmpty()
    val kind = snapshot.text.lineSequence().dropWhile { !it.startsWith("Exceção (") }
        .drop(1).firstOrNull()?.substringAfterLast('.')?.take(80).orEmpty()
    val detail = TextView(this).apply {
        text = listOf(version, kind).filter { it.isNotBlank() }.joinToString(" · ")
        setTextColor(dim)
        textSize = 12f
    }
    val status = TextView(this).apply {
        text = "Preparando relatório em Downloads…"
        setTextColor(dim)
        textSize = 12f
    }
    val actions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
    fun action(text: String, run: () -> Unit) = Button(this).apply {
        this.text = text
        isAllCaps = false
        setOnClickListener { run() }
    }
    actions.addView(action("Ver erro") {
        startActivity(Intent(this, CrashDiagnosticsActivity::class.java))
    }, LinearLayout.LayoutParams(0, -2, 1f))
    actions.addView(action("Dispensar") {
        CrashJournal.dismissNotice(this, snapshot.id)
        card.visibility = View.GONE
    }, LinearLayout.LayoutParams(0, -2, 1f))
    card.addView(title)
    card.addView(detail)
    card.addView(status)
    card.addView(actions)
    root.addView(card, LinearLayout.LayoutParams(-1, -2))
    CrashExport.auto(this, snapshot) { result ->
        if (!isFinishing && !isDestroyed) status.text = result
    }
}
