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

/** Apresentação local; as condições e ações continuam na Activity. */
internal data class MonitorLocalAction(
    val icon: Int, val title: String, val emphasized: Boolean,
    val stopsMonitoring: Boolean, val onClick: () -> Unit
)

@Composable
internal fun MonitorLocalActionsContent(actions: List<MonitorLocalAction>) {
    val c = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Ações locais", Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge)
        Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), color = c.surface, contentColor = c.onSurface) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                actions.forEach { action ->
                    val colors = when {
                        action.stopsMonitoring -> ButtonDefaults.buttonColors(containerColor = c.errorContainer, contentColor = c.onErrorContainer)
                        action.emphasized -> ButtonDefaults.buttonColors()
                        else -> ButtonDefaults.buttonColors(containerColor = c.surfaceVariant, contentColor = c.onSurfaceVariant)
                    }
                    Button(onClick = action.onClick, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp), colors = colors,
                        shape = RoundedCornerShape(18.dp), contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(painterResource(action.icon), contentDescription = null, modifier = Modifier.size(24.dp))
                            Text(action.title, Modifier.weight(1f), style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }
}
