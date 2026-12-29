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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import alsistemas.uaicelular.R

/** Apresentação somente; não contém controles de serviço ou de compartilhamento. */
@Composable
internal fun MonitorLocalStatusContent(status: MonitorLocalStatus, address: String,
    remoteName: String? = null, onRemoteDetails: () -> Unit = {}) {
    val c = MaterialTheme.colorScheme
    val warning = status == MonitorLocalStatus.RECOVERING || status == MonitorLocalStatus.STOPPED
    val active = status == MonitorLocalStatus.RUNNING
    val background = when {
        warning -> c.errorContainer
        active -> c.primaryContainer
        else -> c.surfaceVariant
    }
    val foreground = when {
        warning -> c.onErrorContainer
        active -> c.onPrimaryContainer
        else -> c.onSurfaceVariant
    }
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Monitoramento local", Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge)
        Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(28.dp),
            color = background, contentColor = foreground) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(painterResource(R.drawable.ic_phone), null, Modifier.size(38.dp))
                    Box(Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) {
                        remoteName?.let { name ->
                            FilledTonalButton(onClick = onRemoteDetails, modifier = Modifier.heightIn(min = 48.dp)) {
                                Column {
                                    Text(name, style = MaterialTheme.typography.labelLarge, maxLines = 1,
                                        overflow = TextOverflow.Ellipsis)
                                    Text("Ver informações remotas", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
                Text("Este aparelho", style = MaterialTheme.typography.labelLarge)
                Text(status.label, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineSmall)
                Text(status.detail, style = MaterialTheme.typography.bodyMedium)
                Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp),
                    color = c.surface, contentColor = c.onSurface) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(painterResource(R.drawable.ic_wifi), null, Modifier.size(24.dp), tint = c.primary)
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Endereço local", style = MaterialTheme.typography.labelMedium, color = c.onSurfaceVariant)
                            Text(address, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
                Text("Acesso remoto somente por pareamento e permissões locais.", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
