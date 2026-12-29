package alsistemas.uaicelular.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import alsistemas.uaicelular.R
import alsistemas.uaicelular.core.RemotePreparationPolicy

internal data class PreparationLine(val title: String, val state: String, val note: String)

/** Somente apresentação dos estados recebidos; não concede permissões nem envia comandos. */
@Composable internal fun PreparationSummaryContent(
    lines: List<PreparationLine>, fromCache: Boolean, onDismiss: () -> Unit
) {
    val c = MaterialTheme.colorScheme
    val ready = lines.count { it.state == RemotePreparationPolicy.READY }
    // O que exige ação vem primeiro.
    val groups = listOf(
        Triple(RemotePreparationPolicy.SETUP, "Precisa configurar", R.drawable.ic_settings),
        Triple(RemotePreparationPolicy.READY, "Prontos", R.drawable.ic_shield),
        Triple(RemotePreparationPolicy.SESSION, "Liberados por sessão", R.drawable.ic_clock),
        Triple(RemotePreparationPolicy.OFF, "Desativados", R.drawable.ic_power),
    )
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Preparação do monitorado", Modifier.semantics { heading() },
            style = MaterialTheme.typography.titleLarge, color = c.onSurface)
        Text("$ready de ${lines.size} prontos", style = MaterialTheme.typography.bodyMedium,
            color = c.onSurfaceVariant)
        LinearProgressIndicator(progress = { if (lines.isEmpty()) 0f else ready.toFloat() / lines.size },
            modifier = Modifier.fillMaxWidth().height(8.dp))
        if (fromCache) Text("Informação armazenada. Atualize a conexão para confirmar.",
            style = MaterialTheme.typography.bodySmall, color = c.error)
        groups.forEach { (state, label, icon) ->
            val items = lines.filter { it.state == state }
            if (items.isNotEmpty()) {
                val attention = state == RemotePreparationPolicy.SETUP
                Text("$label (${items.size})", Modifier.padding(top = 8.dp).semantics { heading() },
                    style = MaterialTheme.typography.titleSmall, color = c.onSurface)
                items.forEach { line ->
                    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
                        color = if (attention) c.errorContainer else c.surfaceVariant,
                        contentColor = if (attention) c.onErrorContainer else c.onSurfaceVariant) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(22.dp))
                            Column(Modifier.weight(1f)) {
                                Text(line.title, style = MaterialTheme.typography.titleSmall)
                                Text(line.note, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }
        Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
            Text("Fechar")
        }
    }
}
