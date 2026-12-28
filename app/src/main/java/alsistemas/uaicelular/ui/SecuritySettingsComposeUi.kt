package alsistemas.uaicelular.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import alsistemas.uaicelular.R

/** Somente apresentação; credenciais e revogação continuam nos fluxos existentes. */
@Composable internal fun SecuritySettingsContent(onCredentials: () -> Unit, onRevoke: () -> Unit) {
    val c = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(30.dp),
            color = c.primaryContainer, contentColor = c.onPrimaryContainer) {
            Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(painterResource(R.drawable.ic_shield), null, Modifier.size(38.dp))
                Text("Proteção de credenciais", style = MaterialTheme.typography.headlineSmall)
                Text("O armazenamento das credenciais é protegido pelo Android Keystore. Compartilhe a chave somente entre seus próprios aparelhos.",
                    style = MaterialTheme.typography.bodyMedium)
            }
        }
        Text("Pareamento", style = MaterialTheme.typography.titleLarge)
        Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(26.dp), color = c.surface) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("IP e chave de pareamento", style = MaterialTheme.typography.titleMedium)
                Text("A chave não é exibida nesta página. Abra a tela de credenciais apenas quando necessário.",
                    style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
                OutlinedButton(onClick = onCredentials, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                    Text("Mostrar/copiar chave")
                }
            }
        }
        Text("Controle de acessos", style = MaterialTheme.typography.titleLarge)
        Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(26.dp),
            color = c.errorContainer, contentColor = c.onErrorContainer) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(painterResource(R.drawable.ic_logout), null, Modifier.size(28.dp))
                Text("Revogar acessos", style = MaterialTheme.typography.titleLarge)
                Text("A troca da chave invalida a chave anterior. Todos os controladores deverão parear novamente. A operação exige confirmação e não pode ser desfeita.",
                    style = MaterialTheme.typography.bodyMedium)
                Button(onClick = onRevoke, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = c.error, contentColor = c.onError)) {
                    Text("Trocar chave e revogar acessos")
                }
            }
        }
    }
}
