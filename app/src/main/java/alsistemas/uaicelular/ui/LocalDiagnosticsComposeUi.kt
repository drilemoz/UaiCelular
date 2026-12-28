package alsistemas.uaicelular.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import alsistemas.uaicelular.R

/** Apresentação de diagnóstico local; não solicita permissões nem altera o serviço. */
@Composable internal fun LocalDiagnosticsContent(
    running: Boolean,
    network: List<Pair<String, String>>,
    permissions: List<Pair<String, String>>,
    recovery: List<Pair<String, String>>
) {
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(30.dp),
            color = colors.primaryContainer, contentColor = colors.onPrimaryContainer) {
            Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(painterResource(R.drawable.ic_activity), null, Modifier.size(34.dp))
                Text("Diagnóstico local", style = MaterialTheme.typography.labelLarge)
                Text(if (running) "Servidor ativo" else "Servidor parado",
                    style = MaterialTheme.typography.headlineSmall)
                Text("Estado atual deste aparelho. O estado do servidor não indica, por si só, que todas as permissões estejam concedidas.",
                    style = MaterialTheme.typography.bodyMedium)
            }
        }
        DiagnosticsGroup("Serviço e rede", R.drawable.ic_wifi, network)
        DiagnosticsGroup("Permissões e acessos", R.drawable.ic_shield, permissions)
        DiagnosticsGroup("Estado e recuperação", R.drawable.ic_activity, recovery)
    }
}

@Composable private fun DiagnosticsGroup(title: String, icon: Int, entries: List<Pair<String, String>>) {
    val colors = MaterialTheme.colorScheme
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), color = colors.surface) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Icon(painterResource(icon), null, Modifier.size(22.dp), tint = colors.primary)
                Text(title, Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
            }
            entries.forEachIndexed { index, (label, value) ->
                if (index > 0) HorizontalDivider()
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(label, style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
                    Text(value.ifBlank { "Sem registro" }, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}

@Composable internal fun LocalDiagnosticsPermissionsHeading() {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text("Acessos opcionais", style = MaterialTheme.typography.titleLarge)
        Text("As opções abaixo mantêm os pedidos de autorização existentes do Android.",
            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
