package alsistemas.uaicelular.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import alsistemas.uaicelular.R
import alsistemas.uaicelular.transport.AuthenticatedAccess

internal fun IncomingAccessActivity.renderIncomingAccessScreen(
    peers: List<AuthenticatedAccess.Peer>,
    onStop: () -> Unit,
    onBackToMonitor: () -> Unit,
) {
    accessRows.value = peers.map { peer ->
        InternalAccessRow(peer.name.ifBlank { "Aparelho não identificado" }, listOf(
            "IP de origem" to peer.address.ifBlank { "—" },
            "Método informado" to peer.method.ifBlank { "—" },
            "Primeira consulta" to fmt(peer.sinceMs),
            "Última consulta" to fmt(peer.lastSeenMs)))
    }
    if (root.childCount == 0) root.addView(managerCompose(dark) {
        IncomingAccessContent(accessRows.value, onStop, onBackToMonitor)
    })
}

@Composable
private fun IncomingAccessContent(rows: List<InternalAccessRow>, onStop: () -> Unit, onBackToMonitor: () -> Unit) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedButton(onClick = onBackToMonitor, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
            Text("Voltar ao aplicativo")
        }
        Text("UAI CELULAR", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        ManagerInfo("Acesso remoto detectado", "Este celular recebeu uma consulta autenticada. Abaixo estão os dados mais recentes do aparelho que acessou o modo monitorado.", iconRes = R.drawable.ic_shield)
        rows.forEachIndexed { index, row ->
            if (index == 1) ManagerTitle("Outros acessos recentes", "Todos usam a chave de pareamento autorizada deste aparelho.")
            InternalAccessCard(row, if (index == 0) "Acesso recente" else "Secundário")
        }
        Button(onClick = onStop, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error, contentColor = MaterialTheme.colorScheme.onError)) {
            Text("Parar acesso")
        }
        Text("Nome e método são informados pelo outro aparelho e servem como referência visual. Não representam identidade independente verificada.",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
