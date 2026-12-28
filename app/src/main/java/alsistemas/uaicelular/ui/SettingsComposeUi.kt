package alsistemas.uaicelular.ui

import android.content.res.Configuration
import alsistemas.uaicelular.R
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private val quickSections = setOf("preparation", "permissions", "connection", "updates", "appearance", "health")

@Composable internal fun SettingsHomeContent(pending: Int, groups: List<SettingsGroup>,
    state: SettingsHubState, onState: (SettingsHubState) -> Unit,
    onPermissions: () -> Unit, onExit: () -> Unit, onOpen: (SettingsDestination) -> Unit) {
    val query = state.query
    val selected = state.category
    val searching = query.isNotBlank()
    val focusManager = LocalFocusManager.current
    val groupedResults = remember(query, selected, groups) {
        SettingsSearchPolicy.groupResults(groups, { it.entries }) { group, entry ->
            when {
                searching -> SettingsSearchPolicy.matches(query, "${group.title} ${entry.title} ${entry.hint}")
                selected != null -> group.title == selected
                else -> entry.section in quickSections
            }
        }
    }
    val results = groupedResults.flatMap { it.second }
    val c = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth().padding(bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        if (!searching && selected != null) SettingsPageHeading(categoryTitle(selected), onExit)
        else SettingsPageHeading("Ajustes", onExit)
        if (!searching && selected == null) {
            Text("Preferências e permissões", color = c.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
        }
        OutlinedTextField(value = query, onValueChange = { onState(state.copy(query = it)) },
            modifier = Modifier.fillMaxWidth(), singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
            label = { Text("Pesquisar configurações") }, shape = RoundedCornerShape(28.dp),
            leadingIcon = { Icon(painterResource(R.drawable.ic_search), null, Modifier.size(22.dp)) },
            trailingIcon = { if (query.isNotEmpty()) SettingsClearSearchButton { onState(state.copy(query = "")) } })
        if (!searching && selected == null) {
            Surface(color = c.primaryContainer, contentColor = c.onPrimaryContainer,
                shape = RoundedCornerShape(30.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.clickable(role = Role.Button, onClick = onPermissions).padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Icon(painterResource(R.drawable.ic_shield), null, Modifier.size(32.dp))
                    Text("Permissões do aparelho", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                    Text(if (pending > 0) "$pending pendência(s) · toque para revisar" else "Acessos solicitáveis revisados",
                        style = MaterialTheme.typography.bodyMedium)
                    Text("Revisar permissões ›", style = MaterialTheme.typography.labelLarge)
                }
            }
            Text("Categorias", Modifier.semantics { heading() }, color = c.onSurface, style = MaterialTheme.typography.titleLarge)
            Surface(shape = RoundedCornerShape(26.dp), color = c.surfaceContainer, modifier = Modifier.fillMaxWidth()) {
                Column {
                    groups.forEachIndexed { index, group ->
                        SettingsListItem(group.entries.first().icon, categoryTitle(group.title), "${group.entries.size} opções") {
                            onState(state.copy(category = group.title))
                        }
                        if (index != groups.lastIndex) HorizontalDivider(Modifier.padding(start = 68.dp))
                    }
                }
            }
        }
        if (searching || selected == null) {
            Text(if (searching) "Resultados da busca" else "Acesso rápido", Modifier.semantics { heading() }, color = c.onSurface,
                style = MaterialTheme.typography.titleLarge)
        }
        if (searching) Text(if (results.size == 1) "1 resultado" else "${results.size} resultados",
            Modifier.semantics { liveRegion = LiveRegionMode.Polite }, color = c.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        if (results.isEmpty()) {
            Surface(shape = RoundedCornerShape(24.dp), color = c.surfaceContainer, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(painterResource(R.drawable.ic_search), null, Modifier.size(28.dp), tint = c.primary)
                    Text("Nenhuma opção encontrada", Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
                    Text("Tente outro termo ou limpe a busca.", color = c.onSurfaceVariant)
                    if (searching) OutlinedButton(onClick = { onState(state.copy(query = "")) },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Limpar busca") }
                }
            }
        } else if (searching) {
            groupedResults.forEach { (group, entries) ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(categoryTitle(group.title), Modifier.weight(1f).semantics { heading() },
                        style = MaterialTheme.typography.titleMedium, color = c.onSurface)
                    Text(entries.size.toString(), color = c.onSurfaceVariant,
                        style = MaterialTheme.typography.labelMedium)
                }
                SettingsResultList(entries, onOpen)
            }
        } else {
            SettingsResultList(results, onOpen)
        }
    }
}

/** Ação compacta com descrição acessível, compartilhada pelas duas buscas de Ajustes. */
@Composable internal fun SettingsClearSearchButton(onClear: () -> Unit) {
    IconButton(onClick = onClear, modifier = Modifier.size(48.dp)) {
        Icon(painterResource(R.drawable.ic_clear_search), contentDescription = "Limpar busca")
    }
}

private fun categoryTitle(title: String): String = when (title) {
    "SEGURANÇA E PERMISSÕES" -> "Segurança e permissões"
    "RECUPERAÇÃO E LOCALIZAÇÃO" -> "Recuperação e localização"
    "CÂMERA E TELA" -> "Câmera e tela"
    "ARQUIVOS E APLICATIVOS" -> "Arquivos e aplicativos"
    "ALERTAS E COMUNICAÇÃO" -> "Alertas e comunicação"
    else -> "Aparência e aplicativo"
}

@Composable private fun SettingsResultList(entries: List<SettingsDestination>, onOpen: (SettingsDestination) -> Unit) {
    Surface(shape = RoundedCornerShape(26.dp), color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth()) {
        Column {
            entries.forEachIndexed { index, item ->
                SettingsListItem(item.icon, item.title, item.hint) { onOpen(item) }
                if (index != entries.lastIndex) HorizontalDivider(Modifier.padding(start = 68.dp))
            }
        }
    }
}

@Composable private fun SettingsListItem(icon: Int, title: String, detail: String, action: () -> Unit) {
    val c = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = action)
        .heightIn(min = 68.dp).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.size(40.dp).background(c.primaryContainer, CircleShape), contentAlignment = Alignment.Center) {
            Icon(painterResource(icon), null, Modifier.size(22.dp), tint = c.onPrimaryContainer)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(title, color = c.onSurface, style = MaterialTheme.typography.titleMedium)
            Text(detail, color = c.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        }
        Text("›", Modifier.clearAndSetSemantics { }, color = c.onSurfaceVariant, style = MaterialTheme.typography.headlineSmall)
    }
}

@Composable internal fun SettingsPageHeading(title: String, onBack: () -> Unit) {
    val c = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilledTonalIconButton(onClick = onBack) {
            Icon(painterResource(R.drawable.ic_back), "Voltar", Modifier.size(22.dp))
        }
        Text(title, Modifier.weight(1f).semantics { heading() }, color = c.onSurface, style = MaterialTheme.typography.headlineSmall)
    }
}

private data class AppearanceOption(val key: String, val title: String, val detail: String,
    val background: Color, val panel: Color, val accent: Color, val text: Color, val onAccent: Color, val panelText: Color)

@Composable internal fun SettingsAppearanceContent(current: String, onSelect: (String) -> Unit) {
    val c = MaterialTheme.colorScheme
    val systemDark = (LocalConfiguration.current.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
    fun option(key: String, title: String, detail: String, dark: Boolean, amoled: Boolean = false): AppearanceOption {
        val colors = appComposeColorScheme(dark, amoled)
        return AppearanceOption(key, title, detail, colors.surface, colors.primaryContainer,
            colors.primary, colors.onSurface, colors.onPrimary, colors.onPrimaryContainer)
    }
    val light = option("light", "Claro", "Superfícies claras e suaves", false)
    val options = listOf(light,
        option("dark", "Escuro", "Contraste confortável à noite", true),
        option("amoled", "Preto AMOLED", "Fundo preto", true, true),
        option("system", "Seguir o sistema", "Acompanha o Android", systemDark))
    var previewKey by remember(current) { mutableStateOf(current) }
    val preview = options.firstOrNull { it.key == previewKey } ?: light
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Personalize sua experiência", Modifier.semantics { heading() }, color = c.onSurface, style = MaterialTheme.typography.titleLarge)
        Text("Experimente os temas antes de aplicar. A prévia usa informações ilustrativas.",
            color = c.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
        AppearancePreview(preview)
        Text("Tema em uso: ${options.firstOrNull { it.key == current }?.title ?: light.title}",
            style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
        Column(Modifier.fillMaxWidth().selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEach { option ->
                val checked = option.key == preview.key
                Surface(shape = RoundedCornerShape(24.dp), color = if (checked) c.primaryContainer else c.surfaceContainer,
                    contentColor = if (checked) c.onPrimaryContainer else c.onSurface, modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.selectable(selected = checked, role = Role.RadioButton, onClick = { previewKey = option.key })
                        .heightIn(min = 64.dp).padding(14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(40.dp).background(option.background, CircleShape).padding(9.dp), contentAlignment = Alignment.Center) {
                            Box(Modifier.fillMaxSize().background(option.accent, CircleShape))
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(option.title, style = MaterialTheme.typography.titleMedium)
                            Text(option.detail, style = MaterialTheme.typography.bodySmall)
                            if (option.key == current) Text("Em uso", style = MaterialTheme.typography.labelMedium)
                        }
                        RadioButton(selected = checked, onClick = null)
                    }
                }
            }
        }
        Button(onClick = { onSelect(preview.key) }, enabled = preview.key != current,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
            Text(if (preview.key == current) "Tema atual" else "Aplicar tema")
        }
        if (preview.key != current) OutlinedButton(onClick = { previewKey = current },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Restaurar prévia") }
    }
}

@Composable private fun AppearancePreview(option: AppearanceOption) {
    val c = MaterialTheme.colorScheme
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(30.dp), color = c.surfaceVariant) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Prévia · ${option.title}", style = MaterialTheme.typography.labelLarge, color = c.onSurfaceVariant)
            Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), color = option.background, contentColor = option.text) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Energia", Modifier.weight(1f), style = MaterialTheme.typography.headlineSmall)
                        Icon(painterResource(R.drawable.ic_battery), null, Modifier.size(24.dp), tint = option.accent)
                    }
                    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), color = option.panel, contentColor = option.panelText) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Nível da bateria", style = MaterialTheme.typography.labelLarge)
                            Text("78%", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold, color = option.accent)
                            Box(Modifier.fillMaxWidth().height(8.dp).background(option.panelText.copy(alpha = .13f), CircleShape)) {
                                Box(Modifier.fillMaxWidth(.78f).fillMaxHeight().background(option.accent, CircleShape))
                            }
                            Text("+730 mA · Carregando", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    Surface(Modifier.fillMaxWidth(), color = option.accent, contentColor = option.onAccent, shape = CircleShape) {
                        Box(Modifier.padding(12.dp), contentAlignment = Alignment.Center) {
                            Text("Ver histórico", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }
}
