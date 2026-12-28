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

internal data class HealthPreference(val title: String, val detail: String, val enabled: Boolean, val icon: Int)

@Composable internal fun HealthSettingsContent(level: String, reason: String,
    options: List<HealthPreference>, actions: List<() -> Unit>) {
    val c = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Opções locais deste aparelho. Monitorado e controlador podem ter configurações diferentes.",
            style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
        val critical = level == "CRITICAL"
        Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(30.dp),
            color = if (critical) c.errorContainer else c.primaryContainer,
            contentColor = if (critical) c.onErrorContainer else c.onPrimaryContainer) {
            Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(painterResource(R.drawable.ic_activity), null, Modifier.size(34.dp))
                Text("Estado local · última avaliação", style = MaterialTheme.typography.labelLarge)
                Text(HealthDisplayPolicy.levelLabel(level), style = MaterialTheme.typography.headlineSmall)
                Text(reason, style = MaterialTheme.typography.bodyMedium)
            }
        }
        Text("Preferências de proteção", style = MaterialTheme.typography.titleLarge)
        Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(26.dp), color = c.surface) {
            Column {
                options.forEachIndexed { index, option ->
                    if (index > 0) HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                    Row(Modifier.fillMaxWidth().toggleable(value = option.enabled, role = Role.Switch,
                        onValueChange = { actions[index]() }).heightIn(min = 64.dp).padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(painterResource(option.icon), null, Modifier.size(22.dp), tint = c.primary)
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(option.title, style = MaterialTheme.typography.titleMedium)
                            Text(option.detail, style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant)
                        }
                        Switch(checked = option.enabled, onCheckedChange = null)
                    }
                }
            }
        }
        Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), color = c.surfaceVariant) {
            Text("Faixas sugeridas: bateria ≤20% ou ≥38 °C para atenção; ≤10% ou ≥43 °C para alerta crítico. O Android pode sinalizar severidade térmica independentemente. Esses limites são orientativos e têm histerese.",
                Modifier.padding(16.dp), style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant)
        }
    }
}

@Composable internal fun HealthDeliveryContent(channels: List<Pair<String, String>>,
    attempts: List<Pair<String, String>>, onAndroid: () -> Unit, onRefresh: () -> Unit, onTest: () -> Unit) {
    val c = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Entrega de notificações", style = MaterialTheme.typography.titleLarge)
        Text("Diagnóstico local: permissão, aplicativo e canais. Enviado não significa lido.",
            style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
        HealthDetailGroup(channels)
        Button(onClick = onTest, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Enviar notificação de teste") }
        OutlinedButton(onClick = onAndroid, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Ajustar notificações no Android") }
        TextButton(onClick = onRefresh, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Atualizar diagnóstico") }
        Text("Últimas tentativas", style = MaterialTheme.typography.titleLarge)
        Text("Até seis registros, sem conteúdo sensível.", style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant)
        if (attempts.isEmpty()) Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), color = c.surface) {
            Text("Nenhuma tentativa registrada.", Modifier.padding(18.dp), color = c.onSurfaceVariant)
        } else HealthDetailGroup(attempts)
    }
}

@Composable private fun HealthDetailGroup(rows: List<Pair<String, String>>) {
    val c = MaterialTheme.colorScheme
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), color = c.surface) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            rows.forEachIndexed { index, (label, value) ->
                if (index > 0) HorizontalDivider()
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(label, style = MaterialTheme.typography.labelMedium, color = c.onSurfaceVariant)
                    Text(value, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}
