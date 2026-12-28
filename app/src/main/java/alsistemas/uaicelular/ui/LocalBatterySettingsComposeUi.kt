package alsistemas.uaicelular.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import alsistemas.uaicelular.R

@Composable internal fun LocalBatterySettingsContent(
    enabled: Boolean, active: Boolean, remote: Boolean,
    onToggle: () -> Unit, onHistory: () -> Unit, onRestrictions: () -> Unit
) {
    val c = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(30.dp),
            color = c.primaryContainer, contentColor = c.onPrimaryContainer) {
            Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(painterResource(R.drawable.ic_battery), null, Modifier.size(38.dp))
                Text("Estado observado", style = MaterialTheme.typography.labelLarge)
                Text(LocalBatteryStatus.label(enabled, active, remote), style = MaterialTheme.typography.headlineSmall)
                Text("Registra bateria, temperatura e sessões mesmo com a tela apagada, quando a coleta estiver ativa.",
                    style = MaterialTheme.typography.bodyMedium)
            }
        }
        Text("Preferência local", style = MaterialTheme.typography.titleLarge)
        Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(26.dp), color = c.surface) {
            Row(Modifier.fillMaxWidth().toggleable(value = enabled, role = Role.Switch,
                onValueChange = { onToggle() }).heightIn(min = 64.dp).padding(18.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("Coleta contínua local", style = MaterialTheme.typography.titleMedium)
                    Text(if (enabled) "Autorizada neste aparelho" else "Desativada neste aparelho",
                        style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
                }
                Switch(checked = enabled, onCheckedChange = null)
            }
        }
        Text("A coleta local é opcional e não ativa compartilhamento remoto. Desativá-la preserva o histórico; o Monitorado pode continuar coletando se estiver autorizado.",
            style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
        Text("Medições e autonomia", style = MaterialTheme.typography.titleLarge)
        Button(onClick = onHistory, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
            Icon(painterResource(R.drawable.ic_activity), null, Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text("Ver medições e histórico")
        }
        OutlinedButton(onClick = onRestrictions, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
            Text("Restrições do Android e WakeLock")
        }
        Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), color = c.surfaceVariant) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(painterResource(R.drawable.ic_clock), null, Modifier.size(22.dp))
                    Text("Sobre a coleta", style = MaterialTheme.typography.titleMedium)
                }
                Text("A mesma rotina amostra no máximo a cada 30 segundos, sem duas notificações permanentes. A coleta contínua pode consumir mais bateria e não ignora restrições do Android. WakeLock permanece opcional apenas para Monitorado.",
                    style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
