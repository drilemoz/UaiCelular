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
import androidx.compose.ui.text.style.TextAlign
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
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items.forEach { item ->
                Surface(onClick = item.onClick, modifier = Modifier.weight(1f).fillMaxHeight().heightIn(min = 48.dp), shape = RoundedCornerShape(20.dp),
                    color = if (item.selected) c.primaryContainer else c.surface,
                    contentColor = if (item.selected) c.onPrimaryContainer else c.onSurface) {
                    Column(Modifier.padding(horizontal = 6.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(painterResource(item.icon), null, Modifier.size(28.dp))
                        Text(item.title, style = MaterialTheme.typography.titleSmall, textAlign = TextAlign.Center)
                        Text(if (item.title == "Tela" && item.selected) "Parar" else item.detail,
                            style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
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
