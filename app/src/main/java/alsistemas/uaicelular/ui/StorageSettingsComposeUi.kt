package alsistemas.uaicelular.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import alsistemas.uaicelular.R

/** Página informativa; não solicita permissões nem executa operações de arquivos. */
@Composable
internal fun StorageSettingsContent(
    supported: Boolean,
    sharing: Boolean,
    onFolderInfo: () -> Unit,
    onPrivacyInfo: () -> Unit,
) {
    val c = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(30.dp),
            color = c.primaryContainer, contentColor = c.onPrimaryContainer) {
            Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(painterResource(R.drawable.ic_folder_download), null, Modifier.size(38.dp))
                Text("Pasta de transferências", style = MaterialTheme.typography.titleMedium)
                Text("Downloads/Uai Celular", style = MaterialTheme.typography.headlineSmall)
                Text(when {
                    !supported -> "Requer Android 10 ou superior"
                    sharing -> "Monitoramento ativo"
                    else -> "Monitoramento parado"
                }, style = MaterialTheme.typography.bodyLarge)
                Text("Pasta fixa, criada automaticamente, sem selecionar diretório.",
                    style = MaterialTheme.typography.bodyMedium)
                OutlinedButton(onClick = onFolderInfo, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                    Text("Informações da pasta")
                }
            }
        }
        Text("Privacidade", style = MaterialTheme.typography.titleLarge)
        Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), color = c.surface) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Icon(painterResource(R.drawable.ic_shield), null, Modifier.size(28.dp), tint = c.primary)
                Text("Acesso limitado", style = MaterialTheme.typography.titleMedium)
                Text("Somente arquivos criados ou recebidos pelo próprio aplicativo. Arquivos pessoais de outros aplicativos continuam protegidos pelo Android.",
                    style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
                OutlinedButton(onClick = onPrivacyInfo, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                    Text("Informações de segurança")
                }
            }
        }
        Text("Limites de transferência", style = MaterialTheme.typography.titleLarge)
        Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), color = c.surface) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("2 GiB", style = MaterialTheme.typography.headlineMedium, color = c.primary)
                Text("Por arquivo ou lote", style = MaterialTheme.typography.bodyMedium)
                HorizontalDivider()
                Text("20 arquivos", style = MaterialTheme.typography.headlineMedium, color = c.primary)
                Text("Por lote", style = MaterialTheme.typography.bodyMedium)
            }
        }
        Text("Arquivos antes autorizados por seletores SAF não entram automaticamente na nova pasta. Você pode enviá-los pelo controlador, escolhendo o arquivo individualmente para o envio.",
            style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
    }
}
