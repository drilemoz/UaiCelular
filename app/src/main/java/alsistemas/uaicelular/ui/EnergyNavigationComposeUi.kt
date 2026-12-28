package alsistemas.uaicelular.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import alsistemas.uaicelular.R

@Composable internal fun EnergyNavigation(section: String, remote: Boolean, paired: Boolean,
    onSection: (String) -> Unit, onSource: (Boolean) -> Unit) {
    val entries = listOf(Triple("resumo", "Resumo", R.drawable.ic_battery),
        Triple("testes", "Testes", R.drawable.ic_activity),
        Triple("historico", "Histórico", R.drawable.ic_energy_history),
        Triple("source", if (remote) "Remoto" else "Local", if (remote) R.drawable.ic_monitor else R.drawable.ic_phone))
    var expanded by remember { mutableStateOf(false) }
    val c = MaterialTheme.colorScheme
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val columns = if (maxWidth >= 288.dp && LocalDensity.current.fontScale <= 1.2f) 4 else if (maxWidth >= 160.dp) 2 else 1
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            entries.chunked(columns).forEach { group ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    group.forEach { (key, title, icon) ->
                        val source = key == "source"
                        val selected = key == section
                        Box(Modifier.weight(1f)) {
                            val shape = RoundedCornerShape(16.dp)
                            val surface = if (selected) c.primaryContainer else if (source) c.secondaryContainer else c.surface
                            val foreground = if (selected) c.onPrimaryContainer else if (source) c.onSecondaryContainer else c.onSurfaceVariant
                            val action = if (source) Modifier.clickable(role = Role.Button) { expanded = true }
                                else Modifier.selectable(selected = selected, role = Role.Tab) { onSection(key) }
                            Column(Modifier.fillMaxWidth().clip(shape).background(surface).then(action)
                                .heightIn(min = 56.dp).padding(horizontal = 2.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                Icon(painterResource(icon), if (source) "Origem: ${if (remote) "Remoto" else "Este aparelho"}. Alterar" else null,
                                    Modifier.size(20.dp), tint = foreground)
                                Text(if (source) "$title ▾" else title, style = MaterialTheme.typography.labelMedium,
                                    color = foreground, textAlign = TextAlign.Center)
                            }
                            if (source) DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                DropdownMenuItem(text = { Text(if (!remote) "✓ Este aparelho" else "Este aparelho") },
                                    onClick = { expanded = false; onSource(false) })
                                DropdownMenuItem(text = { Text(if (remote) "✓ Remoto" else "Remoto") }, enabled = paired,
                                    onClick = { expanded = false; onSource(true) })
                                if (!paired) DropdownMenuItem(text = { Text("Pareie um aparelho em Controlar") }, enabled = false, onClick = {})
                            }
                        }
                    }
                }
            }
        }
    }
}
