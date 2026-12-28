package alsistemas.uaicelular.ui

import android.widget.LinearLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/** Exclusivo das páginas internas de Ajustes. Estado e ações são fornecidos pela Activity. */
internal fun MainActivity.settingsDetailRow(
    iconRes: Int, title: String, subtitle: String = "",
    dangerous: Boolean = false, badge: SettingsBadgeKind = SettingsBadgeKind.ACTION,
    actionLabel: String? = null, onClick: () -> Unit
) = energyCompose {
    SettingsDetailRow(iconRes, title, subtitle, if (dangerous) SettingsBadgeKind.DANGER else badge,
        actionLabel, onClick)
}

@Composable private fun SettingsDetailRow(
    iconRes: Int, title: String, subtitle: String, badge: SettingsBadgeKind,
    actionLabel: String?, onClick: () -> Unit
) {
    val c = MaterialTheme.colorScheme
    val active = badge == SettingsBadgeKind.ACTIVE
    val warning = badge == SettingsBadgeKind.DANGER || badge == SettingsBadgeKind.WARNING
    val isState = active || badge == SettingsBadgeKind.INACTIVE || warning
    val tone = if (warning) c.error else if (active) c.primary else c.onSurfaceVariant
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), color = c.surfaceContainer) {
        Row(Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 72.dp).padding(16.dp),
            verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.size(40.dp).background(if (warning) c.errorContainer else c.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center) {
                Icon(painterResource(iconRes), null, Modifier.size(22.dp),
                    tint = if (warning) c.onErrorContainer else c.onPrimaryContainer)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = if (warning) c.error else c.onSurface)
                if (subtitle.isNotBlank()) Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
                if (isState || actionLabel != null) {
                    Text(actionLabel ?: badge.label, style = MaterialTheme.typography.labelMedium, color = tone)
                }
            }
            Text("›", Modifier.clearAndSetSemantics { }, style = MaterialTheme.typography.titleLarge, color = c.onSurfaceVariant)
        }
    }
}

internal fun MainActivity.settingsDetailHeader(iconRes: Int, title: String, subtitle: String = "") = energyCompose {
    val c = MaterialTheme.colorScheme
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(26.dp),
        color = c.primaryContainer, contentColor = c.onPrimaryContainer) {
        Row(Modifier.padding(18.dp), horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Icon(painterResource(iconRes), null, Modifier.size(28.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge)
                if (subtitle.isNotBlank()) Text(subtitle, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

internal fun MainActivity.settingsDetailNote(text: String) = energyCompose {
    Text(text, Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp),
        style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

internal fun MainActivity.settingsDetailSubheading(text: String) = energyCompose {
    Text(text, Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp).semantics { heading() },
        style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
}

internal fun MainActivity.settingsDetailIntro(layout: LinearLayout, text: String) {
    if (text.isNotBlank()) layout.addView(settingsDetailNote(text))
    sectionGap(layout, 8)
}

/** Dados apenas de leitura: não recebem clique nem modificam preferências. */
internal fun MainActivity.settingsDetailMetric(name: String, value: String) = energyCompose {
    val c = MaterialTheme.colorScheme
    Surface(Modifier.fillMaxWidth().padding(vertical = 3.dp), shape = RoundedCornerShape(16.dp),
        color = c.surfaceContainer) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(name, style = MaterialTheme.typography.labelLarge, color = c.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.bodyLarge, color = c.onSurface)
        }
    }
}

internal fun MainActivity.settingsDetailButton(title: String, emphasis: Boolean = false, onClick: () -> Unit) = energyCompose {
    if (emphasis) Button(onClick = onClick, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
        Text(title)
    } else OutlinedButton(onClick = onClick, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
        Text(title)
    }
}

internal fun MainActivity.settingsDetailActionPair(parent: LinearLayout, firstTitle: String,
    first: () -> Unit, secondTitle: String, second: () -> Unit, emphasizeFirst: Boolean = false) {
    // Largura integral para manter os rótulos legíveis mesmo com fontes ampliadas.
    parent.addView(settingsDetailButton(firstTitle, emphasizeFirst, first))
    sectionGap(parent, 6)
    parent.addView(settingsDetailButton(secondTitle, onClick = second))
}

internal fun MainActivity.settingsDetailSummary(title: String, note: String, icon: Int) =
    settingsDetailHeader(icon, title, note)

internal fun MainActivity.settingsDetailStatusRow(icon: Int, title: String, detail: String = "",
    status: String? = null, onClick: () -> Unit) = settingsDetailRow(icon, title, detail,
        actionLabel = status, onClick = onClick)

internal fun MainActivity.settingsDetailToggle(icon: Int, title: String, detail: String,
    enabled: Boolean, onToggle: () -> Unit) = settingsDetailRow(icon, title, detail,
        badge = SettingsBadgeKind.forEnabled(enabled), onClick = onToggle)

internal fun MainActivity.settingsDetailFilters(choices: List<Pair<String, String>>, selected: Int,
    onSelect: (Int) -> Unit) = energyCompose {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        choices.forEachIndexed { index, (title, note) ->
            FilterChip(selected = index == selected, onClick = { onSelect(index) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                label = {
                    Column(Modifier.padding(vertical = 6.dp)) {
                        Text(title, style = MaterialTheme.typography.titleSmall)
                        Text(note, style = MaterialTheme.typography.bodySmall)
                    }
                })
        }
    }
}
