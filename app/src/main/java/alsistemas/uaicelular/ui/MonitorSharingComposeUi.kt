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

/** Apresentação dos estados existentes; as ações e confirmações permanecem na Activity. */
internal data class MonitorSharingItem(
    val icon: Int, val title: String, val detail: String,
    val selected: Boolean, val onClick: () -> Unit
)

@Composable
internal fun MonitorSharingContent(items: List<MonitorSharingItem>) {
    val c = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Captura e compartilhamento", Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge)
        MonitorPrivacyNotice("Tela e câmera exigem autorização local; o controlador não pode ativá-las sozinho.")
        Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), color = c.surface, contentColor = c.onSurface) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items.forEachIndexed { index, item ->
                    if (index > 0) HorizontalDivider()
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Surface(shape = RoundedCornerShape(14.dp),
                            color = if (item.selected) c.primaryContainer else c.surfaceVariant,
                            contentColor = if (item.selected) c.onPrimaryContainer else c.onSurfaceVariant) {
                            Icon(painterResource(item.icon), null, Modifier.padding(12.dp).size(24.dp))
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(item.title, style = MaterialTheme.typography.titleMedium)
                            Text(item.detail, style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
                        }
                    }
                    OutlinedButton(onClick = item.onClick, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                        Text(if (item.title == "Tela" && item.selected) "Parar compartilhamento de tela" else "Abrir ${item.title.lowercase()}")
                    }
                }
            }
        }
    }
}

@Composable
internal fun MonitorPrivacyNotice(message: String) {
    val c = MaterialTheme.colorScheme
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = c.surfaceVariant, contentColor = c.onSurfaceVariant) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(painterResource(R.drawable.ic_info), null, Modifier.size(20.dp))
            Text(message, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
        }
    }
}
