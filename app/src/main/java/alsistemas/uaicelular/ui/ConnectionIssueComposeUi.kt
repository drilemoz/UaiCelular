package alsistemas.uaicelular.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import alsistemas.uaicelular.R

/** Read-only failure presentation; actions and classification belong to the caller. */
@Composable
internal fun ConnectionIssueContent(
    issue: ConnectionIssue, host: String, attempt: String?, localVersion: String,
    onRetry: () -> Unit, onEdit: () -> Unit, onCopy: () -> Unit
) {
    val c = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth().padding(bottom = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(shape = RoundedCornerShape(26.dp), color = c.errorContainer,
            contentColor = c.onErrorContainer, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(painterResource(if (issue.code == ConnectionIssue.Code.VERSION) R.drawable.ic_shield else R.drawable.ic_activity),
                    contentDescription = null, modifier = Modifier.size(32.dp))
                Text(issue.title, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineSmall)
                Text(issue.explanation, style = MaterialTheme.typography.bodyMedium)
            }
        }
        Surface(shape = RoundedCornerShape(22.dp), color = c.surface,
            contentColor = c.onSurface, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SelectionContainer {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (issue.code == ConnectionIssue.Code.VERSION) {
                            ConnectionIssueMetric("Este celular", localVersion)
                            ConnectionIssueMetric("Outro celular", issue.remoteVersion ?: "Não identificada")
                        }
                        ConnectionIssueMetric("Endereço", host.ifBlank { "Não configurado" })
                        ConnectionIssueMetric("Última tentativa", attempt ?: "Não informada")
                    }
                }
                HorizontalDivider()
                Text("O que verificar", Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
                issue.checks.forEachIndexed { index, check ->
                    Text("${index + 1}. $check", style = MaterialTheme.typography.bodyMedium)
                }
                Button(onClick = onRetry, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                    Text("Tentar novamente")
                }
                OutlinedButton(onClick = onEdit, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                    Text("Editar conexão")
                }
                TextButton(onClick = onCopy, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                    Text("Copiar diagnóstico")
                }
                Text("Relatório técnico sem a chave de pareamento.", style = MaterialTheme.typography.bodySmall,
                    color = c.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun ConnectionIssueMetric(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}
