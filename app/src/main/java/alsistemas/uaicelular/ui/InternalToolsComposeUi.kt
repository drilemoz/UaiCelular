package alsistemas.uaicelular.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import alsistemas.uaicelular.R

internal data class InternalAccessRow(val name: String, val fields: List<Pair<String, String>>)
internal data class InternalStatusSnapshot(val title: String, val modules: String, val rows: List<InternalAccessRow>)

@Composable internal fun InternalAccessCard(row: InternalAccessRow, badge: String) {
    val c = MaterialTheme.colorScheme
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), color = c.surfaceContainerLow, contentColor = c.onSurface) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (badge.isNotBlank()) Text(badge, style = MaterialTheme.typography.labelMedium, color = c.primary)
            Text(row.name, style = MaterialTheme.typography.titleMedium)
            row.fields.forEach { (label, value) ->
                Text(label, style = MaterialTheme.typography.labelMedium, color = c.onSurfaceVariant)
                Text(value, style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

@Composable internal fun InternalStatusContent(state: InternalStatusSnapshot, onOpen: () -> Unit) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ManagerTitle("Estado do Uai Celular", "Informações locais do aparelho monitorado")
        ManagerInfo(state.title, "Recursos: ${state.modules}", iconRes = R.drawable.ic_shield)
        ManagerTitle("Acessos autenticados recentes (${state.rows.size})", "Últimos 45 segundos")
        if (state.rows.isEmpty()) Text("Nenhum acesso nos últimos 45 segundos.", style = MaterialTheme.typography.bodyMedium)
        state.rows.forEach { InternalAccessCard(it, "Nome informado") }
        Text("O nome é declarado pelo controlador, não uma identidade verificada. A comunicação ocorre por consultas criptografadas, sem conexão permanente.",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Button(onClick = onOpen, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Abrir Monitorado") }
    }
}

@Composable internal fun InternalDetailHeading(iconRes: Int, title: String) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Icon(painterResource(iconRes), null, Modifier.size(24.dp), tint = MaterialTheme.colorScheme.primary)
        Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable internal fun InternalDetailField(label: String, value: String, copy: (() -> Unit)?) {
    val c = MaterialTheme.colorScheme
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = c.surfaceContainerHigh, contentColor = c.onSurface) {
        val action = if (copy == null) Modifier else Modifier.clickable(role = Role.Button, onClickLabel = "Copiar $label", onClick = copy)
        Row(Modifier.fillMaxWidth().then(action).heightIn(min = 48.dp).padding(12.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(label, style = MaterialTheme.typography.labelMedium, color = c.onSurfaceVariant)
                Text(value, style = MaterialTheme.typography.bodyLarge)
            }
            if (copy != null) Icon(painterResource(R.drawable.ic_copy), null, Modifier.size(20.dp), tint = c.primary)
        }
    }
}
