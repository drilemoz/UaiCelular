package alsistemas.uaicelular.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import alsistemas.uaicelular.R

/** Presentation only: actions use the existing local confirmation flows. */
@Composable internal fun PhysicalSettingsContent(
    soundAllowed: Boolean, torchAllowed: Boolean, cameraGranted: Boolean,
    onSound: () -> Unit, onTorch: () -> Unit, onCameraSettings: () -> Unit
) {
    val c = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(30.dp),
            color = c.primaryContainer, contentColor = c.onPrimaryContainer) {
            Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(painterResource(R.drawable.ic_shield), null, Modifier.size(36.dp))
                Text("Autorizações neste aparelho", style = MaterialTheme.typography.headlineSmall)
                Text("O controlador deve estar pareado e ter uma versão compatível. Nenhum controle funciona se o serviço estiver parado. Ativar uma autorização exige confirmação.", style = MaterialTheme.typography.bodyMedium)
            }
        }
        Text("Controles autorizados", style = MaterialTheme.typography.titleLarge)
        PhysicalAuthorizationCard(R.drawable.ic_bell, "Permitir alerta sonoro remoto", soundAllowed,
            "Alerta de até 30 segundos, sujeito ao volume e às restrições do Android.", onSound)
        PhysicalAuthorizationCard(R.drawable.ic_flashlight, "Permitir lanterna remota", torchAllowed,
            "Flash traseiro, quando disponível. Pode aumentar o consumo da bateria.", onTorch)
        Text("Permissão do Android", style = MaterialTheme.typography.titleLarge)
        Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(26.dp), color = c.surface) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(painterResource(R.drawable.ic_remote_camera), null, Modifier.size(26.dp), tint = c.primary)
                    Text("Permissão Câmera do Android", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                }
                Text(if (cameraGranted) "Concedida pelo Android" else "Não concedida pelo Android",
                    style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
                OutlinedButton(onClick = onCameraSettings, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                    Text("Abrir configurações do Android")
                }
            }
        }
        Text("Estas funções não ligam câmera nem microfone. Permitir um controle não executa nenhum comando.",
            style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
    }
}

@Composable private fun PhysicalAuthorizationCard(icon: Int, title: String, allowed: Boolean,
    detail: String, onChange: () -> Unit) {
    val c = MaterialTheme.colorScheme
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(26.dp), color = c.surface) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Icon(painterResource(icon), null, Modifier.size(28.dp), tint = c.primary)
                Text(title, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
            }
            Text(if (allowed) "Autorizado" else "Bloqueado", style = MaterialTheme.typography.labelLarge,
                color = if (allowed) c.primary else c.onSurfaceVariant)
            Text(detail, style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
            if (allowed) {
                Button(onClick = onChange, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = c.errorContainer, contentColor = c.onErrorContainer)) {
                    Text("Revogar autorização")
                }
            } else {
                OutlinedButton(onClick = onChange, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                    Text("Revisar autorização")
                }
            }
        }
    }
}
