package alsistemas.uaicelular.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.ui.platform.ComposeView
import alsistemas.uaicelular.transport.AppVersion

/** Presentation only: keeps the existing connection and clipboard callbacks. */
internal fun MainActivity.connectionIssueCard(host: String): ComposeView {
    val issue = remoteConnection.issue ?: ConnectionIssue(
        ConnectionIssue.Code.UNKNOWN, "Sem resposta", "Não foi possível concluir a consulta.",
        listOf("Confira o serviço remoto, endereço e rede."), "Falha não identificada")
    val attempt = remoteConnection.lastAttemptMs.takeIf { it > 0 }?.let { formatDate(it) }
    return energyCompose {
        ConnectionIssueContent(issue, host, attempt, AppVersion.NAME,
            onRetry = { refreshRemote(silent = false) },
            onEdit = { showManualConnectionDialog() },
            onCopy = { copyConnectionIssue(issue, host, attempt) })
    }
}

private fun MainActivity.copyConnectionIssue(issue: ConnectionIssue, host: String, attempt: String?) {
    val report = buildString {
        append("Uai Celular - diagnóstico de conexão\n")
        append("Versão local: ").append(AppVersion.NAME).append('\n')
        append("Versão remota: ").append(issue.remoteVersion ?: "não identificada").append('\n')
        append("Endereço: ").append(host).append('\n')
        append("Tentativa: ").append(attempt ?: "N/D").append('\n')
        append("Situação: ").append(issue.title).append('\n')
        append("Detalhe: ").append(issue.technical)
    }
    (getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager)
        .setPrimaryClip(ClipData.newPlainText("Diagnóstico Uai Celular", report))
    message("Diagnóstico copiado, sem incluir a chave de pareamento.")
}
