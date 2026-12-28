package alsistemas.uaicelular.ui

import android.view.View
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import alsistemas.uaicelular.R

internal data class PermissionDisplayItem(val access: PermissionAccess, val status: String)
internal data class PermissionDisplayGroup(val name: String, val items: List<PermissionDisplayItem>) {
    val pending get() = items.count { it.status == "Pendente" }
}

/** Somente apresentação; não solicita permissões nem altera opções de compartilhamento. */
@Composable internal fun PermissionCenterContent(
    groups: List<PermissionDisplayGroup>, pendingColor: Color, onCommon: () -> Unit, onSms: () -> Unit,
    onAndroidSettings: () -> Unit, onAccess: (PermissionAccess) -> Unit
) {
    val all = groups.flatMap { it.items }
    val granted = all.count { it.status in listOf("Autorizada", "Aproximada", "Automática") }
    val pending = all.count { it.status == "Pendente" }
    var selected by remember(groups) { mutableIntStateOf(groups.indexOfFirst { it.pending > 0 }.coerceAtLeast(0)) }
    val c = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(shape = RoundedCornerShape(16.dp), color = c.primaryContainer, contentColor = c.onPrimaryContainer) {
            Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(painterResource(R.drawable.ic_shield), null, Modifier.size(22.dp))
                    Text("Acessos do aparelho", Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
                }
                BoxWithConstraints(Modifier.fillMaxWidth()) {
                    val metrics = listOf(granted to "Autorizados", pending to "Pendentes", (all.size - granted - pending) to "Por sessão / indisponíveis")
                    if (maxWidth < 270.dp || LocalDensity.current.fontScale > 1.2f) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            metrics.forEach { (number, label) ->
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                                    Text(number.toString(), style = MaterialTheme.typography.titleMedium)
                                }
                            }
                        }
                    } else Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        metrics.forEach { (number, label) ->
                            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(number.toString(), style = MaterialTheme.typography.headlineSmall)
                                Text(label, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center)
                            }
                        }
                    }
                }
            }
        }
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val commonEnabled = groups[0].pending > 0
            val smsEnabled = groups[1].pending > 0
            val commonLabel = if (commonEnabled) "Solicitar comuns" else "Comuns sem pendências"
            val smsLabel = if (smsEnabled) "Incluir SMS" else "SMS sem pendências"
            if (maxWidth < 290.dp || LocalDensity.current.fontScale > 1.25f) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Button(onCommon, Modifier.fillMaxWidth().heightIn(min = 48.dp), enabled = commonEnabled) { Text(commonLabel, textAlign = TextAlign.Center) }
                    OutlinedButton(onSms, Modifier.fillMaxWidth().heightIn(min = 48.dp), enabled = smsEnabled) { Text(smsLabel, textAlign = TextAlign.Center) }
                }
            } else Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Button(onCommon, Modifier.weight(1f).heightIn(min = 48.dp), enabled = commonEnabled, contentPadding = PaddingValues(8.dp)) { Text(commonLabel, textAlign = TextAlign.Center) }
                OutlinedButton(onSms, Modifier.weight(1f).heightIn(min = 48.dp), enabled = smsEnabled, contentPadding = PaddingValues(8.dp)) { Text(smsLabel, textAlign = TextAlign.Center) }
            }
        }
        Surface(shape = RoundedCornerShape(12.dp), color = c.surfaceContainer) {
            Row(Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onAndroidSettings).heightIn(min = 48.dp).padding(10.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(painterResource(R.drawable.ic_settings), null, Modifier.size(22.dp), tint = c.primary)
                Column(Modifier.weight(1f)) {
                    Text("Permissões no Android", style = MaterialTheme.typography.titleSmall)
                    Text("Abrir ajustes do sistema", style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant)
                }
                Text("›", Modifier.clearAndSetSemantics {}, color = c.onSurfaceVariant)
            }
        }
        BoxWithConstraints(Modifier.fillMaxWidth().selectableGroup()) {
            val columns = when {
                maxWidth < 190.dp || LocalDensity.current.fontScale > 1.7f -> 1
                maxWidth < 310.dp || LocalDensity.current.fontScale > 1.15f -> 2
                else -> 4
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                groups.indices.chunked(columns).forEach { indices ->
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        indices.forEach { index ->
                            val group = groups[index]
                            val active = index == selected
                            Surface(Modifier.weight(1f), shape = RoundedCornerShape(10.dp),
                                color = if (active) c.secondaryContainer else c.surface,
                                contentColor = if (active) c.onSecondaryContainer else c.onSurface,
                                border = BorderStroke(1.dp, if (active) c.primary else c.outlineVariant)) {
                                Column(Modifier.fillMaxWidth().selectable(active, role = Role.Tab, onClick = { selected = index })
                                    .heightIn(min = 48.dp).padding(horizontal = 3.dp, vertical = 7.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(group.name, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center)
                                    Text("${group.pending} pend.", style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center)
                                }
                            }
                        }
                    }
                }
            }
        }
        val group = groups[selected]
        Text("${group.name} · ${group.items.size} opções", Modifier.semantics { heading() }, style = MaterialTheme.typography.titleSmall)
        Surface(shape = RoundedCornerShape(16.dp), color = c.surfaceContainer) {
            Column(Modifier.fillMaxWidth()) {
                group.items.forEachIndexed { index, item ->
                    if (index > 0) HorizontalDivider(Modifier.padding(horizontal = 12.dp), color = c.outlineVariant)
                    PermissionCompactRow(item, pendingColor) { onAccess(item.access) }
                }
            }
        }
        if (selected == 2) Text("Acessibilidade, leitura de notificações e localização permanente dependem de uma etapa manual no Android.", style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant)
        if (selected == 3) Text("Compartilhar tela exige consentimento por sessão. Fotos e arquivos usam o seletor seguro, sem acesso irrestrito.", style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
            Icon(painterResource(R.drawable.ic_shield), null, Modifier.size(18.dp), tint = c.onSurfaceVariant)
            Text("Permissões concedidas não habilitam compartilhamento remoto. Cada recurso continua sujeito às autorizações próprias e ao pareamento.", Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant)
        }
    }
}

@Composable private fun PermissionCompactRow(item: PermissionDisplayItem, pendingColor: Color, onClick: () -> Unit) {
    val c = MaterialTheme.colorScheme
    val statusColor = when (item.status) {
        "Autorizada", "Automática" -> c.tertiary
        "Pendente" -> pendingColor
        else -> c.onSurfaceVariant
    }
    Row(Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick).heightIn(min = 48.dp).padding(horizontal = 12.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(painterResource(item.access.icon), null, Modifier.size(22.dp), tint = c.primary)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(item.access.label, style = MaterialTheme.typography.titleSmall, color = c.onSurface)
            Text(item.access.reason, style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant)
            Text(item.status, style = MaterialTheme.typography.labelMedium, color = statusColor)
        }
        Text("›", Modifier.clearAndSetSemantics {}, color = c.onSurfaceVariant)
    }
}

/** Cabeçalho fixo apenas nesta página; a busca continua sendo a mesma busca global. */
internal fun MainActivity.renderPermissionPageChrome() {
    val showing = mode == 3 && settingsSection == "permissions"
    permissionsHeadingHost.removeAllViews()
    permissionsHeadingHost.visibility = if (showing) View.VISIBLE else View.GONE
    val headerSearch = showing || mode in setOf(0, 1, 5)
    functionSearchLauncher.visibility = if (headerSearch) View.GONE else View.VISIBLE
    content.setPadding(content.paddingLeft, content.paddingTop, content.paddingRight, dp(if (headerSearch) 19 else 68))
    if (showing) permissionsHeadingHost.addView(energyCompose {
        Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            FilledTonalIconButton(onClick = { openSettingsSection("home") }) {
                Icon(painterResource(R.drawable.ic_back), "Voltar")
            }
            Text("Permissões do Android", Modifier.weight(1f).semantics { heading() }, style = MaterialTheme.typography.titleLarge)
            IconButton(onClick = { showAppFunctionSearch() }) {
                Icon(painterResource(R.drawable.ic_search), "Pesquisar funções do aplicativo")
            }
        }
    })
}
