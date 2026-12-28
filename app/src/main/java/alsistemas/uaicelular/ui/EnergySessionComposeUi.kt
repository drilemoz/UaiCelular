package alsistemas.uaicelular.ui

import android.view.View
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

internal data class EnergySessionSummary(val title: String, val date: String?, val active: Boolean,
    val initial: String, val latest: String, val duration: String, val variation: String, val forecast: String?)

internal data class EnergyStatChip(val label: String, val value: String)
internal data class EnergyReportStat(val label: String, val value: String)

@Composable internal fun EnergySessionHero(summary: EnergySessionSummary) {
    val c = MaterialTheme.colorScheme
    Surface(shape = RoundedCornerShape(32.dp), color = c.primaryContainer, contentColor = c.onPrimaryContainer,
        modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(if (summary.active) "Sessão em andamento" else "Sessão registrada", style = MaterialTheme.typography.labelLarge)
            Text(summary.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            summary.date?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                if (maxWidth < 230.dp || LocalDensity.current.fontScale > 1.3f) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        SessionValue("Nível inicial", summary.initial)
                        SessionValue(if (summary.active) "Último nível" else "Nível final", summary.latest)
                    }
                } else Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column(Modifier.weight(1f)) { SessionValue("Nível inicial", summary.initial) }
                    Text("→", style = MaterialTheme.typography.titleLarge)
                    Column(Modifier.weight(1f)) { SessionValue(if (summary.active) "Último nível" else "Nível final", summary.latest) }
                }
            }
            HorizontalDivider(color = c.onPrimaryContainer.copy(alpha = .16f))
            SessionValue("Duração observada", summary.duration)
            Text(summary.variation, style = MaterialTheme.typography.titleMedium)
            summary.forecast?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
        }
    }
}

@Composable private fun SessionValue(label: String, value: String) {
    Text(label, style = MaterialTheme.typography.labelMedium)
    Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
}

@Composable private fun EnergyStatsRow(items: List<EnergyStatChip>) {
    if (items.isEmpty()) return
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items.forEach { item ->
            Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.widthIn(min = 120.dp)) {
                Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(item.label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(item.value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable internal fun EnergyActiveSession(summary: EnergySessionSummary, stats: List<EnergyStatChip>, onSolar: (() -> Unit)?,
    onReport: () -> Unit, onFinish: () -> Unit) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        EnergySessionHero(summary)
        EnergyStatsRow(stats)
        Text("Valores até a última leitura salva.",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (onSolar != null) FilledTonalButton(onClick = onSolar, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("XL4015")
            }
            Button(onClick = onReport, modifier = Modifier.heightIn(min = 48.dp)) { Text("Relatório") }
            OutlinedButton(onClick = onFinish, modifier = Modifier.heightIn(min = 48.dp)) { Text("Finalizar") }
        }
    }
}

/** Um gráfico por vez. A View de desenho reutiliza as regras de amostragem existentes. */
@Composable internal fun EnergySessionChart(hasSamples: Boolean, createChart: (String, String, Int, Int) -> View) {
    val c = MaterialTheme.colorScheme
    val options = listOf("percent" to "Nível", "ma" to "Corrente", "temp" to "Temperatura")
    var selected by remember { mutableStateOf("percent") }
    var expanded by remember { mutableStateOf(false) }
    Surface(Modifier.fillMaxWidth().padding(vertical = 12.dp), shape = RoundedCornerShape(24.dp), color = c.surface, contentColor = c.onSurface) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Gráficos", Modifier.weight(1f).semantics { heading() },
                    style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                TextButton(onClick = { expanded = !expanded }) { Text(if (expanded) "Ocultar" else "Ver") }
            }
            if (!expanded) {
                Text("Opcional: nível, corrente e temperatura durante a sessão.", style = MaterialTheme.typography.bodySmall,
                    color = c.onSurfaceVariant)
            } else if (!hasSamples) {
                Text("Sem amostras suficientes para exibir o gráfico.", style = MaterialTheme.typography.bodyMedium)
            } else {
                EnergySelector(options, selected, { true }, { selected = it })
                val title = when (selected) { "ma" -> "Corrente líquida (mA)"; "temp" -> "Temperatura (°C)"; else -> "Nível (%)" }
                Text(title, style = MaterialTheme.typography.labelLarge, color = c.onSurfaceVariant)
                val ink = c.onSurface.toArgb()
                val accent = c.primary.toArgb()
                val chartHeight = EnergyChartPolicy.chartHeightDp(LocalDensity.current.fontScale).dp
                Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp),
                    color = c.surfaceContainerLow, contentColor = c.onSurface) {
                    Box(Modifier.padding(horizontal = 6.dp, vertical = 10.dp)) {
                        key(selected, ink, accent) {
                            AndroidView(factory = { createChart(selected, title, ink, accent) },
                                modifier = Modifier.fillMaxWidth().height(chartHeight))
                        }
                    }
                }
                if (selected == "ma") Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
                    color = c.secondaryContainer, contentColor = c.onSecondaryContainer) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("+ entrada • − saída • 0 sem fluxo", style = MaterialTheme.typography.labelMedium)
                        Text("Linha tracejada: referência zero", style = MaterialTheme.typography.bodySmall)
                    }
                }
                Text("Tempo decorrido · lacunas indicam ausência de amostras válidas", style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant)
            }
        }
    }
}

@Composable internal fun EnergyReportSummary(stats: List<EnergyReportStat>) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        stats.chunked(2).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { item ->
                    Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.weight(1f)) {
                        Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(item.label, style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(item.value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable internal fun EnergyReportDetails(detail: String) {
    var expanded by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TextButton(onClick = { expanded = !expanded }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
            Text(if (expanded) "Ocultar detalhes" else "Mais detalhes")
        }
        if (expanded) SelectionContainer {
            Text(detail, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}
