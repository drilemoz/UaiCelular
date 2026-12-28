package alsistemas.uaicelular.ui

import android.widget.LinearLayout
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import alsistemas.uaicelular.R

internal data class LocalUpdateOption(val key: String, val title: String, val detail: String, val enabled: Boolean)

@Composable internal fun LocalUpdateOverview(installed: String, status: String, checked: String,
    available: String, progress: String?, origin: String?, failed: Boolean) {
    val c = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(30.dp),
            color = c.primaryContainer, contentColor = c.onPrimaryContainer) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(painterResource(R.drawable.ic_folder_download), null, Modifier.size(32.dp))
                Text("Atualizações online", style = MaterialTheme.typography.titleLarge)
                Text(installed, style = MaterialTheme.typography.headlineSmall)
                Text(status, style = MaterialTheme.typography.bodyLarge)
            }
        }
        Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), color = c.surface) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                UpdateDetail("Última consulta", checked)
                if (available.isNotBlank()) { HorizontalDivider(); UpdateDetail("Nova versão", available) }
                progress?.let { HorizontalDivider(); UpdateDetail("Download", it) }
                origin?.let { HorizontalDivider(); UpdateDetail("Origem de instalação", it) }
            }
        }
        if (failed) Surface(shape = RoundedCornerShape(20.dp), color = c.errorContainer, contentColor = c.onErrorContainer) {
            Text("O APK instalado foi preservado. Confira a rede e tente baixar novamente.", Modifier.padding(16.dp))
        }
    }
}

@Composable private fun UpdateDetail(title: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable internal fun LocalUpdateButton(title: String, primary: Boolean, action: () -> Unit) {
    val modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
    if (primary) Button(onClick = action, modifier = modifier) { Text(title) }
    else OutlinedButton(onClick = action, modifier = modifier) { Text(title) }
}

internal fun MainActivity.localUpdateActionPair(layout: LinearLayout, firstTitle: String, first: () -> Unit,
    secondTitle: String, second: () -> Unit, emphasizeFirst: Boolean = false) {
    layout.addView(energyCompose {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            LocalUpdateButton(firstTitle, emphasizeFirst, first)
            LocalUpdateButton(secondTitle, false, second)
        }
    })
}

@Composable internal fun LocalUpdatePreferences(options: List<LocalUpdateOption>, interval: String,
    onToggle: (LocalUpdateOption) -> Unit, onInterval: () -> Unit) {
    val c = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Automação neste aparelho", style = MaterialTheme.typography.titleLarge)
        Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(26.dp), color = c.surface) {
            Column {
                options.forEach { option ->
                    Row(Modifier.fillMaxWidth().toggleable(value = option.enabled, role = Role.Switch,
                        onValueChange = { onToggle(option) }).heightIn(min = 64.dp).padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(option.title, style = MaterialTheme.typography.titleMedium)
                            Text(option.detail, style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
                        }
                        Switch(checked = option.enabled, onCheckedChange = null)
                    }
                    HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                }
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    UpdateDetail("Intervalo em segundo plano", "Aproximadamente a cada $interval")
                    OutlinedButton(onClick = onInterval, modifier = Modifier.fillMaxWidth()) { Text("Alterar intervalo") }
                }
            }
        }
    }
}

/** Seletor visual para a preferência de consulta de atualizações deste aparelho. */
@Composable internal fun LocalUpdateIntervalContent(items: List<Pair<String, String>>,
    selected: Int, onSelect: (Int) -> Unit) {
    val c = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp),
            color = c.primaryContainer, contentColor = c.onPrimaryContainer) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(painterResource(R.drawable.ic_clock), null, Modifier.size(28.dp))
                Text("Periodicidade de verificação", Modifier.semantics { heading() },
                    style = MaterialTheme.typography.titleLarge)
                Text("O Android pode atrasar a execução para economizar energia.",
                    style = MaterialTheme.typography.bodyMedium)
            }
        }
        Text("Escolha um intervalo", style = MaterialTheme.typography.labelLarge,
            color = c.onSurfaceVariant)
        Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items.forEachIndexed { index, (title, detail) ->
                val checked = index == selected
                Surface(Modifier.fillMaxWidth().selectable(selected = checked,
                    role = Role.RadioButton, onClick = { onSelect(index) }),
                    shape = RoundedCornerShape(18.dp),
                    color = if (checked) c.primaryContainer else c.surface,
                    contentColor = if (checked) c.onPrimaryContainer else c.onSurface) {
                    Row(Modifier.heightIn(min = 64.dp).padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(title, style = MaterialTheme.typography.titleMedium)
                            Text(detail, style = MaterialTheme.typography.bodySmall)
                            if (checked) Text("Intervalo atual", style = MaterialTheme.typography.labelMedium)
                        }
                        RadioButton(selected = checked, onClick = null)
                    }
                }
            }
        }
        Text("A escolha é aplicada ao tocar em uma opção.", style = MaterialTheme.typography.bodySmall,
            color = c.onSurfaceVariant)
    }
}

internal fun MainActivity.showLocalUpdateIntervalDialog(items: List<Pair<String, String>>,
    selected: Int, onSelect: (Int) -> Unit) {
    require(items.isNotEmpty())
    val (wrapper, layout) = dialogWrapper()
    lateinit var dialog: android.app.AlertDialog
    layout.addView(energyCompose {
        LocalUpdateIntervalContent(items, selected) { index ->
            dialog.dismiss()
            onSelect(index)
        }
    })
    dialog = themedPopup(this).setView(wrapper).setNegativeButton("Cancelar", null).create()
    showManagedDialog(dialog)
}
