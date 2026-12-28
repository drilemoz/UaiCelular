package alsistemas.uaicelular.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import alsistemas.uaicelular.R

@Composable private fun InfoPanel(content: @Composable ColumnScope.() -> Unit) {
    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surfaceContainer) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
    }
}

@Composable private fun InfoLine(title: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable private fun NewsEntry(title: String, detail: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick)
        .heightIn(min = 56.dp).padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
            Text(detail, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        Text("›", Modifier.clearAndSetSemantics { }, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.titleLarge)
    }
}

/** Detalhes locais de versão, sem alterar preferências ou marcar a versão como lida. */
@Composable internal fun SettingsNewsDetailContent(title: String, detail: String) {
    val c = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(28.dp),
            color = c.primaryContainer, contentColor = c.onPrimaryContainer) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(painterResource(R.drawable.ic_info), null, Modifier.size(32.dp))
                Text("Histórico de versões", style = MaterialTheme.typography.labelLarge)
                Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
            }
        }
        InfoPanel {
            Text("O que mudou", Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
            SelectionContainer {
                Text(detail, style = MaterialTheme.typography.bodyLarge, color = c.onSurface)
            }
        }
        Text("Pressione o texto para selecionar e copiar.", style = MaterialTheme.typography.bodySmall,
            color = c.onSurfaceVariant)
    }
}

@Composable internal fun SettingsCurrentNewsContent(version: String, current: List<Pair<String, String>>) {
    val colors = MaterialTheme.colorScheme
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(28.dp), color = colors.primaryContainer,
        contentColor = colors.onPrimaryContainer) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(painterResource(R.drawable.ic_info), null, Modifier.size(30.dp))
            Text("Novidades", Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineSmall)
            Text(version, style = MaterialTheme.typography.labelLarge)
            current.forEach { (title, detail) ->
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(detail, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable internal fun SettingsNewsContent(version: String, current: List<Pair<String, String>>,
    previous: List<Pair<String, String>>, onCurrent: () -> Unit, onDetail: (String, String) -> Unit) {
    val focusManager = LocalFocusManager.current
    var query by remember { mutableStateOf("") }
    var limit by remember { mutableStateOf(SettingsNewsPolicy.PAGE_SIZE) }
    val matches = remember(query, previous) { SettingsNewsPolicy.filter(previous, query) }
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SettingsCurrentNewsContent(version, current)
        FilledTonalButton(onClick = onCurrent, modifier = Modifier.fillMaxWidth()) { Text("Ver novidades da versão atual") }
        Text("Histórico das melhorias anteriores", Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(value = query, onValueChange = { query = it; limit = SettingsNewsPolicy.PAGE_SIZE },
            modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("Pesquisar histórico") },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
            shape = RoundedCornerShape(24.dp), leadingIcon = { Icon(painterResource(R.drawable.ic_search), null) },
            trailingIcon = { if (query.isNotEmpty()) SettingsClearSearchButton { query = ""; limit = SettingsNewsPolicy.PAGE_SIZE } })
        Text(if (matches.size == 1) "1 alteração" else "${matches.size} alterações",
            Modifier.semantics { liveRegion = LiveRegionMode.Polite }, style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        InfoPanel {
            if (matches.isEmpty()) {
                Icon(painterResource(R.drawable.ic_search), null, Modifier.size(32.dp),
                    tint = MaterialTheme.colorScheme.primary)
                Text("Nenhuma alteração encontrada", Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
                Text("Tente outro termo ou limpe a busca.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (query.isNotBlank()) OutlinedButton(onClick = { query = ""; limit = SettingsNewsPolicy.PAGE_SIZE },
                    modifier = Modifier.fillMaxWidth()) { Text("Limpar busca") }
            }
            val visible = matches.take(limit)
            visible.forEachIndexed { index, (title, detail) ->
                NewsEntry(title, detail) { onDetail(title, detail) }
                if (index != visible.lastIndex) HorizontalDivider()
            }
            if (matches.size > limit) OutlinedButton(onClick = { limit += SettingsNewsPolicy.PAGE_SIZE }, modifier = Modifier.fillMaxWidth()) {
                Text("Mostrar mais ${minOf(SettingsNewsPolicy.PAGE_SIZE, matches.size - limit)} alterações")
            }
        }
    }
}

/** Ações exclusivamente locais das janelas de novidades; não persistem preferências. */
@Composable internal fun SettingsNewsDialogActions(
    content: @Composable () -> Unit,
    primaryLabel: String,
    onPrimary: () -> Unit,
    secondaryLabel: String? = null,
    onSecondary: (() -> Unit)? = null
) {
    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        content()
        Button(onClick = onPrimary, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
            Text(primaryLabel)
        }
        if (secondaryLabel != null && onSecondary != null) {
            OutlinedButton(onClick = onSecondary, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                Text(secondaryLabel)
            }
        }
    }
}
