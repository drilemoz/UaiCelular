package alsistemas.uaicelular.ui

import android.app.Activity
import android.app.AlertDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowInsets
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import alsistemas.uaicelular.diagnostics.CrashJournal
import alsistemas.uaicelular.diagnostics.CrashExport

/** Tela nativa independente do tema salvo, serviços, pareamento e composição da interface principal. */
class CrashDiagnosticsActivity : Activity() {
    companion object { internal const val RECOVERY = "local_crash_recovery"; private const val SAVE_TXT = 7101 }
    private lateinit var reportView: TextView
    private lateinit var exportStatus: TextView
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val recovery = intent.getBooleanExtra(RECOVERY, false)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val container = ScrollView(this).apply {
            isFillViewport = true
            addView(root)
        }
        container.setOnApplyWindowInsetsListener { view, insets ->
            @Suppress("DEPRECATION")
            if (Build.VERSION.SDK_INT >= 30) {
                val bars = insets.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout())
                view.setPadding(dp(16) + bars.left, dp(16) + bars.top, dp(16) + bars.right, dp(16) + bars.bottom)
            } else {
                view.setPadding(dp(16) + insets.systemWindowInsetLeft, dp(16) + insets.systemWindowInsetTop,
                    dp(16) + insets.systemWindowInsetRight, dp(16) + insets.systemWindowInsetBottom)
            }
            insets
        }
        fun label(value: String, size: Float) = TextView(this).apply { text = value; textSize = size; setPadding(0, dp(6), 0, dp(6)) }
        fun button(value: String, action: () -> Unit) = Button(this).apply { text = value; isAllCaps = false; setOnClickListener { action() } }
        root.addView(label(if (recovery) "Recuperação de falha" else "Diagnóstico de erros", 24f))
        root.addView(label(if (recovery) "Uma falha foi registrada. A inicialização normal foi adiada. Você pode copiar o relatório e tentar abrir novamente sem apagar dados. O aviso automático de novidades será pulado nesta tentativa. Uma cópia técnica será exportada localmente."
            else "Histórico técnico deste aparelho. Falhas recentes são exportadas localmente para Downloads. Nada é enviado automaticamente.", 14f))
        if (recovery) root.addView(button("Tentar abrir normalmente") {
            if (CrashJournal.acknowledge(this)) {
                CrashJournal.prepareManualRetry()
                startActivity(Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP))
                finish()
            } else Toast.makeText(this, "Não foi possível salvar a confirmação.", Toast.LENGTH_LONG).show()
        })
        val actions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        actions.addView(button("Copiar") {
            getSystemService(ClipboardManager::class.java)?.setPrimaryClip(ClipData.newPlainText("Diagnóstico de erros", reportView.text))
            Toast.makeText(this, "Relatório copiado", Toast.LENGTH_SHORT).show()
        }, LinearLayout.LayoutParams(0, -2, 1f))
        actions.addView(button("Compartilhar") {
            startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"; putExtra(Intent.EXTRA_TEXT, reportView.text.toString())
            }, "Compartilhar diagnóstico"))
        }, LinearLayout.LayoutParams(0, -2, 1f))
        root.addView(actions)
        exportStatus = label("", 13f)
        root.addView(exportStatus)
        root.addView(button("Salvar TXT") {
            runCatching {
                startActivityForResult(Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TITLE, "Uai-Celular-diagnostico-${System.currentTimeMillis()}.txt")
                }, SAVE_TXT)
            }.onFailure { exportStatus.text = "Não foi possível abrir o seletor de arquivos." }
        })
        root.addView(button("Atualizar relatório") { refresh() })
        if (!recovery) root.addView(button("Limpar registros locais") {
            AlertDialog.Builder(this).setTitle("Limpar registros locais?")
                .setMessage("Somente os relatórios de falhas deste app serão excluídos. O histórico do Android, as cópias em Downloads e os dados do aplicativo permanecem.")
                .setNegativeButton("Cancelar", null).setPositiveButton("Limpar") { _, _ ->
                    CrashJournal.clearLocal(this); refresh()
                }.show()
        })
        reportView = label("", 13f).apply { setTextIsSelectable(true); typeface = android.graphics.Typeface.MONOSPACE }
        root.addView(reportView, LinearLayout.LayoutParams(-1, -2))
        root.addView(button(if (recovery) "Fechar" else "Voltar") { finish() })
        setContentView(container)
        container.requestApplyInsets()
        refresh()
        val snapshot = CrashJournal.latestSnapshot(this)
        if (snapshot != null) {
            exportStatus.text = "Preparando cópia em Downloads…"
            CrashExport.auto(this, snapshot) { status ->
                if (!isFinishing && !isDestroyed) exportStatus.text = status
            }
        }
    }

    @Deprecated("Compatibilidade com o seletor de documentos nativo")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != SAVE_TXT || resultCode != RESULT_OK) return
        val uri = data?.data ?: return
        exportStatus.text = "Salvando relatório…"
        CrashExport.saveDocument(this, uri, reportView.text.toString()) { ok ->
            if (!isFinishing && !isDestroyed) exportStatus.text = if (ok) "Relatório salvo." else "Falha ao salvar relatório."
        }
    }

    private fun refresh() { reportView.text = CrashJournal.report(this) }
}

internal fun MainActivity.openCrashRecovery() {
    startActivity(Intent(this, CrashDiagnosticsActivity::class.java).putExtra(CrashDiagnosticsActivity.RECOVERY, true))
    finish()
}
