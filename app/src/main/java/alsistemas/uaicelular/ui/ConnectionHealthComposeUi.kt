package alsistemas.uaicelular.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import alsistemas.uaicelular.R

/** Relatório somente de leitura; ações e agendamento continuam na Activity. */
@Composable internal fun ConnectionHealthReport(
    device: String, recentState: String, availability: String,
    entries: List<Pair<String, String>>, failureReason: String?,
    history: List<ConnectionHistoryMark>, count: Int
) {
    val c = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(30.dp),
            color = c.primaryContainer, contentColor = c.onPrimaryContainer) {
            Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(painterResource(R.drawable.ic_activity), null, Modifier.size(32.dp))
                Text(device, style = MaterialTheme.typography.labelLarge)
                Text(recentState, style = MaterialTheme.typography.titleLarge)
                Text("Disponibilidade observada · últimas 24 h", style = MaterialTheme.typography.labelMedium)
                Text(availability, style = MaterialTheme.typography.headlineLarge)
                Text("Apenas consultas realizadas. Intervalos sem amostra não representam tempo online nem offline. Não há socket TCP permanente.", style = MaterialTheme.typography.bodyMedium)
            }
        }
        Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), color = c.surface) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Respostas e latência", style = MaterialTheme.typography.titleLarge)
                entries.forEachIndexed { index, (title, value) ->
                    if (index > 0) HorizontalDivider()
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(title, style = MaterialTheme.typography.labelMedium, color = c.onSurfaceVariant)
                        Text(value, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
        if (failureReason != null) Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp),
            color = c.errorContainer, contentColor = c.onErrorContainer) {
            Text("Última falha: $failureReason", Modifier.padding(16.dp))
        }
        Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), color = c.surface) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(if (count == 0) "Histórico de verificações" else "Últimas $count verificações", style = MaterialTheme.typography.titleLarge)
                if (history.isEmpty()) Text("Nenhuma amostra nas últimas 24 horas.", color = c.onSurfaceVariant)
                history.chunked(5).forEach { marks ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        marks.forEach { mark ->
                            val (symbol, description, color) = when (mark) {
                                ConnectionHistoryMark.RESPONSE -> Triple("✓", "Resposta autenticada", c.primaryContainer)
                                ConnectionHistoryMark.FAILURE -> Triple("×", "Falha de consulta", c.errorContainer)
                                ConnectionHistoryMark.GAP -> Triple("·", "Sem verificação", c.surfaceVariant)
                            }
                            Surface(Modifier.weight(1f).semantics { contentDescription = description },
                                shape = RoundedCornerShape(10.dp), color = color,
                                contentColor = when (mark) {
                                    ConnectionHistoryMark.RESPONSE -> c.onPrimaryContainer
                                    ConnectionHistoryMark.FAILURE -> c.onErrorContainer
                                    ConnectionHistoryMark.GAP -> c.onSurfaceVariant
                                }) {
                                Box(Modifier.heightIn(min = 36.dp).padding(4.dp), contentAlignment = Alignment.Center) {
                                    Text(symbol, style = MaterialTheme.typography.titleMedium)
                                }
                            }
                        }
                        repeat(5 - marks.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
                Text("✓ respondeu   × falhou   · sem verificação", style = MaterialTheme.typography.bodySmall)
                Text("O Android pode adiar sondagens em segundo plano.", style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant)
            }
        }
        Text("Preferências e ações", style = MaterialTheme.typography.titleLarge)
    }
}
