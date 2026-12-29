package alsistemas.uaicelular.ui

import android.widget.LinearLayout
import alsistemas.uaicelular.R
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Hospeda a interface Compose com a paleta compartilhada; ações ficam no controlador existente. */
internal fun MainActivity.energyCompose(body: @Composable () -> Unit): ComposeView {
    val dark = darkTheme()
    val amoled = amoledTheme()
    return ComposeView(this).apply {
        layoutParams = LinearLayout.LayoutParams(-1, -2)
        // AlertDialog nativo tem uma janela separada, sem owners da Activity.
        setViewTreeLifecycleOwner(this@energyCompose)
        setViewTreeViewModelStoreOwner(this@energyCompose)
        setViewTreeSavedStateRegistryOwner(this@energyCompose)
        setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
        setContent {
            MaterialTheme(colorScheme = appComposeColorScheme(dark, amoled), typography = appComposeTypography, shapes = appComposeShapes) { body() }
        }
    }
}

internal data class EnergyMetric(val title: String, val value: String, val icon: Int, val tone: Int)
internal data class EnergyOption(val key: String, val title: String, val detail: String, val icon: Int)

@Composable internal fun EnergySelector(options: List<Pair<String, String>>, selected: String,
    enabled: (String) -> Boolean, onSelect: (String) -> Unit) {
    val colors = MaterialTheme.colorScheme
    BoxWithConstraints(Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp)).background(colors.surface).padding(4.dp)) {
        val stack = maxWidth < (options.size * 92).dp || LocalDensity.current.fontScale > 1.2f
        if (stack) Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            options.forEach { (key, title) -> EnergyChoice(title, key == selected, enabled(key), Modifier.fillMaxWidth()) { onSelect(key) } }
        } else Row(Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            options.forEach { (key, title) -> EnergyChoice(title, key == selected, enabled(key), Modifier.weight(1f)) { onSelect(key) } }
        }
    }
}

@Composable private fun EnergyChoice(title: String, selected: Boolean, enabled: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val c = MaterialTheme.colorScheme
    val fill by animateColorAsState(if (selected) c.primary else Color.Transparent, label = "seleção")
    Box(modifier.clip(CircleShape).background(fill)
        .selectable(selected = selected, enabled = enabled, role = Role.Tab, onClick = onClick)
        .heightIn(min = 48.dp).padding(horizontal = 8.dp, vertical = 10.dp), contentAlignment = Alignment.Center) {
        Text(title, color = if (!enabled) c.onSurfaceVariant.copy(alpha = .55f) else if (selected) c.onPrimary else c.onSurface,
            fontSize = 13.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal, textAlign = TextAlign.Center)
    }
}

@Composable internal fun EnergyOverview(level: Int, status: String, source: String?, forecast: String?, fresh: Boolean,
    direction: String, flow: Double?, metrics: List<EnergyMetric>) {
    val c = MaterialTheme.colorScheme
    val ring by animateFloatAsState(if (level in 0..100) level / 100f else 0f, label = "nível de carga")
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Surface(modifier = Modifier.fillMaxWidth(), color = c.primaryContainer, contentColor = c.onPrimaryContainer, shape = RoundedCornerShape(28.dp)) {
            Column(Modifier.fillMaxWidth().padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(Modifier.sizeIn(maxWidth = if (tallScreen()) 176.dp else 132.dp).fillMaxWidth().aspectRatio(1f), contentAlignment = Alignment.Center) {
                    Canvas(Modifier.fillMaxSize().padding(6.dp)) {
                        val stroke = 10.dp.toPx()
                        drawCircle(c.primary.copy(alpha = .15f), radius = (size.minDimension - stroke) / 2, style = Stroke(stroke))
                        if (level in 0..100 && ring > 0f) drawArc(c.primary, -90f, ring * 360, false,
                            topLeft = androidx.compose.ui.geometry.Offset(stroke / 2, stroke / 2),
                            size = androidx.compose.ui.geometry.Size(size.width - stroke, size.height - stroke), style = Stroke(stroke, cap = StrokeCap.Round))
                    }
                    Text(if (level in 0..100) "$level%" else "—",
                        style = if (LocalDensity.current.fontScale > 1.3f) MaterialTheme.typography.headlineLarge
                            else MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                }
                Text(listOfNotNull(status, source).joinToString(" · "), style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
                Text(direction, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
                if (!fresh) Text("Leitura anterior · não é uma medição ao vivo", textAlign = TextAlign.Center)
                if (forecast != null) Surface(color = c.surface, contentColor = c.onSurface, shape = CircleShape) {
                    Row(Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(painterResource(R.drawable.ic_clock), null, Modifier.size(16.dp))
                        Text(forecast, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val columns = if (maxWidth < 300.dp || LocalDensity.current.fontScale > 1.3f) 1 else 2
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                metrics.chunked(columns).forEach { chunk -> Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    chunk.forEach { metric -> EnergyMetricTile(metric, Modifier.weight(1f), flow) }
                    repeat(columns - chunk.size) { Spacer(Modifier.weight(1f)) }
                } }
            }
        }
        Text("+ entrada de energia  •  − saída de energia", color = c.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
    }
}

/** Só aumenta os blocos quando há altura e a fonte não foi ampliada. */
@Composable internal fun tallScreen(): Boolean =
    androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp >= 720 && LocalDensity.current.fontScale <= 1.15f

@Composable private fun EnergyMetricTile(metric: EnergyMetric, modifier: Modifier, flow: Double?) {
    val c = MaterialTheme.colorScheme
    val dark = c.surface.red < .5f
    val tone = if (metric.tone == 0 || metric.tone == 1) {
        if (flow != null && flow < 0) 2 else if (flow != null && flow > 0) 0 else 1
    } else metric.tone
    val backgrounds = if (dark) listOf(0xFF20392E, 0xFF382B50, 0xFF482F28, 0xFF26374F)
        else listOf(0xFFDBF3E3, 0xFFECE1FF, 0xFFFFE6D8, 0xFFDFEBFF)
    val foregrounds = if (dark) listOf(0xFFBCE9CE, 0xFFE7D6FF, 0xFFFFCDB2, 0xFFCCE1FF)
        else listOf(0xFF205F3D, 0xFF54318F, 0xFF894324, 0xFF31578D)
    Surface(modifier = modifier, color = Color(backgrounds[tone]), contentColor = Color(foregrounds[tone]), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = if (tallScreen()) 14.dp else 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(painterResource(metric.icon), contentDescription = null, modifier = Modifier.size(22.dp))
                Text(metric.title, style = MaterialTheme.typography.bodySmall)
            }
            Text(metric.value, fontSize = if (tallScreen()) 22.sp else 18.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable internal fun EnergyCollectionHint(forTest: Boolean, enabled: Boolean, onSettings: () -> Unit) {
    val c = MaterialTheme.colorScheme
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = c.surfaceVariant) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(if (enabled) "Coleta contínua não está ativa" else if (forTest) "Coleta contínua necessária" else "Histórico em primeiro plano",
                style = MaterialTheme.typography.titleSmall)
            Text(if (forTest) "Ative a coleta local para medir mesmo com a tela apagada. Não ativa acesso remoto."
                else "A bateria é registrada enquanto o app está aberto. Para registrar em segundo plano, ative a coleta local.",
                style = MaterialTheme.typography.bodySmall)
            TextButton(onClick = onSettings, modifier = Modifier.align(Alignment.End)) { Text("Configurar coleta") }
        }
    }
}

@Composable internal fun EnergyTestOptions(options: List<EnergyOption>, onSelect: (String) -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val columns = if (maxWidth >= 280.dp && LocalDensity.current.fontScale <= 1.3f) 2 else 1
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            options.chunked(columns).forEach { chunk ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    chunk.forEach { item ->
                        val c = MaterialTheme.colorScheme
                        val (container, content) = when (item.key) {
                            "SOLAR" -> c.primaryContainer to c.onPrimaryContainer
                            "ELECTRIC" -> c.secondaryContainer to c.onSecondaryContainer
                            "DISCHARGE" -> c.tertiaryContainer to c.onTertiaryContainer
                            else -> c.surfaceVariant to c.onSurfaceVariant
                        }
                        Surface(modifier = Modifier.weight(1f), shape = RoundedCornerShape(26.dp),
                            color = container, contentColor = content) {
                            Column(Modifier.fillMaxWidth().heightIn(min = if (tallScreen()) 180.dp else 132.dp)
                                .clickable(role = Role.Button) { onSelect(item.key) }.padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically)) {
                                Box(Modifier.size(64.dp).clip(CircleShape).background(c.surface),
                                    contentAlignment = Alignment.Center) {
                                    Icon(painterResource(item.icon), null, Modifier.size(34.dp), tint = c.primary)
                                }
                                Text(item.title, style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
                                Text(item.detail, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                            }
                        }
                    }
                    repeat(columns - chunk.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable internal fun EnergyHistoryRow(icon: Int, title: String, detail: String, onClick: () -> Unit) {
    val c = MaterialTheme.colorScheme
    Surface(color = c.surfaceVariant, contentColor = c.onSurface, shape = RoundedCornerShape(22.dp), modifier = Modifier.padding(bottom = 8.dp)) {
        Row(Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick).padding(14.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            val charging = icon == R.drawable.ic_battery_charging
            Box(Modifier.size(44.dp).clip(CircleShape).background(if (charging) c.tertiaryContainer else c.primaryContainer),
                contentAlignment = Alignment.Center) {
                Icon(painterResource(icon), null, Modifier.size(23.dp),
                    tint = if (charging) c.onTertiaryContainer else c.onPrimaryContainer)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(detail, style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant)
            }
            Text("›", fontSize = 22.sp)
        }
    }
}

internal data class EnergyMenuOption(val title: String, val action: () -> Unit)

internal fun MainActivity.renderEnergyHeader(options: () -> List<EnergyMenuOption>) {
    content.addView(energyCompose {
        val c = MaterialTheme.colorScheme
        var expanded by remember { mutableStateOf(false) }
        var items by remember { mutableStateOf(emptyList<EnergyMenuOption>()) }
        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Energia", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = c.onSurface)
                Text("Bateria e autonomia", style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
            }
            IconButton(onClick = { showAppFunctionSearch() }) {
                Icon(painterResource(R.drawable.ic_search), "Pesquisar funções", tint = c.onSurface)
            }
            Box {
                IconButton(onClick = { items = options(); expanded = true }) {
                    Icon(painterResource(R.drawable.ic_more_vertical), "Opções da bateria", tint = c.onSurface)
                }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    if (items.isEmpty()) DropdownMenuItem(text = { Text("Aguardando leitura remota") }, onClick = {}, enabled = false)
                    items.forEach { item -> DropdownMenuItem(text = { Text(item.title) }, onClick = {
                        expanded = false
                        // A ação consulta o estado atual, não a leitura em que o menu abriu.
                        options().firstOrNull { it.title == item.title }?.action?.invoke()
                    }) }
                }
            }
            IconButton(onClick = { openSettingsModule() }) {
                Icon(painterResource(R.drawable.ic_settings), "Abrir ajustes", tint = c.onSurface)
            }
        }
    })
    gap(2)
}

@Composable internal fun EnergyRemoteStatus(status: String, loading: Boolean, onRefresh: () -> Unit) {
    val c = MaterialTheme.colorScheme
    Surface(color = c.surface, shape = RoundedCornerShape(22.dp)) {
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(status, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
            IconButton(onClick = onRefresh, enabled = !loading) {
                if (loading) CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
                else Icon(painterResource(R.drawable.ic_refresh), "Atualizar leitura remota", tint = c.primary)
            }
        }
    }
}

@Composable internal fun EnergySectionHeading(title: String, subtitle: String? = null) {
    Column(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface)
        subtitle?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
}

@Composable internal fun EnergyNotice(message: String, warning: Boolean = false) {
    val c = MaterialTheme.colorScheme
    Surface(Modifier.fillMaxWidth().padding(vertical = 4.dp), shape = RoundedCornerShape(20.dp),
        color = if (warning) c.errorContainer else c.surface,
        contentColor = if (warning) c.onErrorContainer else c.onSurfaceVariant) {
        Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Icon(painterResource(R.drawable.ic_info), null, Modifier.size(22.dp))
            Text(message, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable internal fun EnergyEmptyState(title: String, detail: String, action: String? = null, onAction: () -> Unit = {}) {
    val c = MaterialTheme.colorScheme
    Surface(Modifier.fillMaxWidth().padding(vertical = 8.dp), color = c.surface, contentColor = c.onSurface,
        shape = RoundedCornerShape(28.dp)) {
        Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(painterResource(R.drawable.ic_activity), null, Modifier.size(36.dp), tint = c.primary)
            Text(title, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
            Text(detail, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
            action?.let { FilledTonalButton(onClick = onAction) { Text(it) } }
        }
    }
}

@Composable internal fun EnergyElectricalDiagnostic(summary: List<Pair<String, String>>, raw: List<Pair<String, String>>,
    notes: List<String>, rawNotes: List<String>) {
    val c = MaterialTheme.colorScheme
    var expanded by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        EnergySectionHeading("Diagnóstico elétrico", "Leitura da bateria e origem da medição")
        Surface(Modifier.fillMaxWidth(), color = c.primaryContainer, contentColor = c.onPrimaryContainer,
            shape = RoundedCornerShape(28.dp)) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                summary.forEach { (label, value) ->
                    Text(label, style = MaterialTheme.typography.labelMedium)
                    SelectionContainer { Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold) }
                }
            }
        }
        notes.forEach { EnergyNotice(it) }
        OutlinedButton(onClick = { expanded = !expanded }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
            Text(if (expanded) "Ocultar valores brutos" else "Valores brutos e médias")
        }
        if (expanded) Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), color = c.surface, contentColor = c.onSurface) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                raw.forEach { (label, value) ->
                    Text(label, style = MaterialTheme.typography.labelMedium, color = c.onSurfaceVariant)
                    SelectionContainer { Text(value, style = MaterialTheme.typography.bodyLarge) }
                    HorizontalDivider()
                }
                rawNotes.forEach { Text(it, style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant) }
            }
        }
    }
}
