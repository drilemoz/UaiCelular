package alsistemas.uaicelular.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import alsistemas.uaicelular.R

/** Modelo de apresentação; não contém chave, nem executa operações remotas. */
internal data class MonitorAccessRow(val name: String, val address: String, val method: String, val onDetails: () -> Unit)

@Composable
internal fun MonitorAccessContent(rows: List<MonitorAccessRow>, windowSeconds: Long) {
    val c = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Acessos autenticados", Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge)
        Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), color = c.surface, contentColor = c.onSurface) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(shape = RoundedCornerShape(16.dp), color = c.primaryContainer, contentColor = c.onPrimaryContainer) {
                        Icon(painterResource(R.drawable.ic_shield), null, Modifier.padding(12.dp).size(26.dp))
                    }
                    Column(Modifier.weight(1f)) {
                        Text(if (rows.isEmpty()) "Aguardando consultas" else "${rows.size} ${if (rows.size == 1) "acesso recente" else "acessos recentes"}", style = MaterialTheme.typography.titleMedium)
                        Text("Últimos $windowSeconds s", style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant)
                    }
                }
                if (rows.isEmpty()) {
                    Text("Nenhum acesso autenticado neste intervalo.", style = MaterialTheme.typography.bodyMedium)
                } else {
                    rows.forEachIndexed { index, row ->
                        if (index > 0) HorizontalDivider()
                        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(row.name.ifBlank { "Aparelho não identificado" }, style = MaterialTheme.typography.titleMedium)
                            Text("IP de origem: ${row.address}", style = MaterialTheme.typography.bodyMedium)
                            Text("Método informado: ${row.method}", style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant)
                            OutlinedButton(onClick = row.onDetails, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                                Text("Ver detalhes")
                            }
                        }
                    }
                }
                Text("Não há socket permanente. Os nomes e métodos são informados pelo cliente autenticado.", style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant)
            }
        }
    }
}

@Composable
internal fun MonitorAccessDetailContent(fields: List<Pair<String, String>>, stillRecent: Boolean) {
    val c = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), color = c.primaryContainer, contentColor = c.onPrimaryContainer) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(if (stillRecent) "Consulta autenticada recente" else "Último registro disponível", style = MaterialTheme.typography.titleMedium)
                Text("Identidade e método declarados pelo cliente autenticado; não constituem verificação independente.", style = MaterialTheme.typography.bodyMedium)
            }
        }
        SelectionContainer {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                fields.forEachIndexed { index, (label, value) ->
                    if (index > 0) HorizontalDivider()
                    Text(label, style = MaterialTheme.typography.labelMedium, color = c.onSurfaceVariant)
                    Text(value, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
        Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = c.errorContainer, contentColor = c.onErrorContainer) {
            Text("O acesso não é uma sessão TCP contínua. Interromper ou trocar a chave afeta todos os controladores.", Modifier.padding(12.dp), style = MaterialTheme.typography.bodyMedium)
        }
    }
}
