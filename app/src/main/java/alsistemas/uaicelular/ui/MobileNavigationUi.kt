package alsistemas.uaicelular.ui

import android.view.View
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import alsistemas.uaicelular.R

/** A Activity conserva as rotas; Compose apenas apresenta a navegação. */
internal fun MainActivity.renderMobileHeader() {
    val (title, subtitle) = when (mode) {
        1 -> "Controlar" to "Seus aparelhos · central de controle"
        0 -> "Monitorado" to "Compartilhamento deste telefone"
        else -> "Uai Celular" to "Controle seguro dos seus aparelhos"
    }
    val shortcut = when (mode) {
        1 -> preparationShortcut.value
        0 -> PreparationShortcut(alsistemas.uaicelular.core.RemotePreparationPolicy.pendingCount(
            alsistemas.uaicelular.core.RemotePreparation.entries(this))) { showMonitorPreparationDialog() }
        else -> null
    }
    content.addView(energyCompose {
        MainSectionHeading(title, subtitle, onSettings = { openSettingsModule() }, onSearch = { showAppFunctionSearch() },
            preparation = shortcut,
            onInfo = if (mode == 0) ({ showAppNotice("Privacidade",
                "Tela e câmera exigem autorização local; o controlador não pode ativá-las sozinho.\n\n" +
                "Permissões e privacidade podem ser revisadas em Ajustes.\n\n" +
                "Acesso remoto somente por pareamento e permissões locais.\n\n" +
                "Somente em aparelhos próprios ou autorizados. Dados compartilhados exigem permissões locais.",
                R.drawable.ic_info) }) else null)
    })
    sectionGap(content, 8)
}

internal class PreparationShortcut(val pending: Int, val onOpen: () -> Unit)

@Composable
internal fun MainSectionHeading(title: String, subtitle: String, onSettings: () -> Unit, onSearch: () -> Unit,
    preparation: PreparationShortcut? = null, onInfo: (() -> Unit)? = null) {
    val c = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold, color = c.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
        }
        preparation?.let { shortcut ->
            IconButton(onClick = shortcut.onOpen) {
                Box {
                    Icon(painterResource(R.drawable.ic_shield),
                        if (shortcut.pending > 0) "Preparação do monitorado, ${shortcut.pending} para configurar"
                        else "Preparação do monitorado", tint = c.onSurface)
                    if (shortcut.pending > 0) Box(Modifier.align(Alignment.TopEnd).size(8.dp)
                        .background(c.error, CircleShape))
                }
            }
        }
        onInfo?.let { open ->
            IconButton(onClick = open) {
                Icon(painterResource(R.drawable.ic_info), "Privacidade e permissões", tint = c.onSurface)
            }
        }
        IconButton(onClick = onSearch) {
            Icon(painterResource(R.drawable.ic_search), "Pesquisar funções", tint = c.onSurface)
        }
        IconButton(onClick = onSettings) {
            Icon(painterResource(R.drawable.ic_settings), "Abrir ajustes", tint = c.onSurface)
        }
    }
}

internal fun MainActivity.renderBottomNavigation() {
    bottomNavigation.removeAllViews()
    bottomNavigation.visibility = if (mode == 3 || mode == 4) View.GONE else View.VISIBLE
    if (mode == 3 || mode == 4) return
    val entries = listOf(
        Triple(1, R.drawable.ic_monitor, "Controlar"),
        Triple(0, R.drawable.ic_shield, "Monitorado"),
        Triple(5, R.drawable.ic_battery, "Energia"),
    )
    val navHeight = AppearancePolicy.navigationHeightDp(resources.configuration.fontScale).coerceAtLeast(80)
    val selectedMode = mode
    bottomNavigation.addView(energyCompose {
        MainNavigationContent(entries, selectedMode, navHeight) { destination -> navigateMainTab(destination) }
    })
}

@Composable
internal fun MainNavigationContent(entries: List<Triple<Int, Int, String>>, selectedMode: Int,
    navHeight: Int, onSelect: (Int) -> Unit) {
    val c = MaterialTheme.colorScheme
    // A raiz Android já aplica os insets de sistema; não repetir o padding no Compose.
    NavigationBar(containerColor = c.surface, contentColor = c.onSurface,
        tonalElevation = 0.dp, windowInsets = WindowInsets(0, 0, 0, 0)) {
        entries.forEach { (destination, icon, title) ->
            NavigationBarItem(selected = selectedMode == destination,
                onClick = { onSelect(destination) },
                modifier = Modifier.heightIn(min = navHeight.dp),
                icon = { Icon(painterResource(icon), contentDescription = null) },
                label = { Text(title, maxLines = 2, textAlign = TextAlign.Center) },
                alwaysShowLabel = true,
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = c.onPrimaryContainer, selectedTextColor = c.primary,
                    indicatorColor = c.primaryContainer, unselectedIconColor = c.onSurfaceVariant,
                    unselectedTextColor = c.onSurfaceVariant))
        }
    }
}
