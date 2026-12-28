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

/** Somente apresentação das duas permissões verificadas; não concede acessos. */
@Composable
internal fun MonitorPreparationContent(
    screenState: String, hasUsage: Boolean, hasLocation: Boolean,
    onDiagnostics: () -> Unit, onPreparation: () -> Unit
) {
    val c = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Permissões e preparação", Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge)
        Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), color = c.surface, contentColor = c.onSurface) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(painterResource(R.drawable.ic_activity), null, Modifier.size(26.dp), tint = c.primary)
                    Text("Estado e permissões do aparelho", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                }
                Text("Tela: ${screenState.ifBlank { "Não informado" }}", style = MaterialTheme.typography.bodyMedium)
                MonitorPermissionStatus("Acesso de uso", hasUsage)
                MonitorPermissionStatus("Localização", hasLocation)
                Text("Estado das duas permissões verificadas; outras autorizações são independentes.",
                    style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant)
                OutlinedButton(onClick = onDiagnostics, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                    Text(if (hasUsage && hasLocation) "Ver diagnóstico" else "Revisar permissões")
                }
            }
        }
        ControllerAuxiliaryCard(R.drawable.ic_shield, "Preparar aparelho para controle remoto",
            "Autorizações e prontidão: atualizações, captura, comandos e permissões", onClick = onPreparation)
    }
}

@Composable
private fun MonitorPermissionStatus(label: String, granted: Boolean) {
    val c = MaterialTheme.colorScheme
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp),
        color = if (granted) c.surfaceVariant else c.errorContainer,
        contentColor = if (granted) c.onSurfaceVariant else c.onErrorContainer) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(label, style = MaterialTheme.typography.labelLarge)
            Text(if (granted) "Concedido pelo Android" else "Pendente", style = MaterialTheme.typography.bodyMedium)
        }
    }
}
