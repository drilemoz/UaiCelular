package alsistemas.uaicelular.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable internal fun EnergyAlertForm(destination: String, initialGoal: Int, initialLow: Int,
    initialHot: Int, cancel: () -> Unit, save: (Int, Int, Int) -> Unit) {
    var goal by remember { mutableStateOf(initialGoal.toString()) }
    var low by remember { mutableStateOf(initialLow.toString()) }
    var hot by remember { mutableStateOf(initialHot.toString()) }
    val g = EnergyFormPolicy.integer(goal, 50..100)
    val l = EnergyFormPolicy.integer(low, 5..40)
    val t = EnergyFormPolicy.integer(hot, 38..55)
    Column(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Metas e alertas", style = MaterialTheme.typography.headlineSmall)
        Text(destination, style = MaterialTheme.typography.labelLarge)
        EnergyPreferenceCard("Meta de carga", "Receber aviso ao atingir o percentual definido.") {
            EnergyNumber("Meta (%)", goal, { goal = it }, "50 a 100%", g == null)
        }
        EnergyPreferenceCard("Bateria baixa", "Aviso de nível baixo da bateria.") {
            EnergyNumber("Limite (%)", low, { low = it }, "5 a 40%", l == null)
        }
        EnergyPreferenceCard("Temperatura", "O alerta não altera a proteção térmica do Android.") {
            EnergyNumber("Temperatura (°C)", hot, { hot = it }, "38 a 55 °C", t == null)
        }
        EnergyFormActions("Salvar alertas", g != null && l != null && t != null, cancel) {
            if (g != null && l != null && t != null) save(g, l, t)
        }
    }
}

@Composable internal fun EnergyCompareForm(captions: List<String>, cancel: () -> Unit, compare: (Int, Int) -> Unit) {
    var first by remember { mutableStateOf("0") }
    var second by remember { mutableStateOf("1") }
    val options = captions.mapIndexed { index, title -> index.toString() to title }
    val a = first.toIntOrNull()
    val b = second.toIntOrNull()
    val valid = a != null && b != null && EnergyFormPolicy.distinctSessions(a, b, captions.size)
    Column(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Comparar sessões", style = MaterialTheme.typography.headlineSmall)
        Text("Compare testes concluídos do mesmo tipo e com condições semelhantes.")
        EnergyChoice("Sessão A", options, first) { first = it }
        EnergyChoice("Sessão B", options, second) { second = it }
        if (!valid) Text("Escolha duas sessões diferentes.", color = MaterialTheme.colorScheme.error)
        EnergyFormActions("Comparar", valid, cancel) { if (a != null && b != null && valid) compare(a, b) }
    }
}

internal data class EnergyComparisonRow(val label: String, val first: String, val second: String)

@Composable internal fun EnergyComparisonResult(first: String, second: String, rows: List<EnergyComparisonRow>,
    difference: String?, warnings: List<String>) {
    Column(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Análise comparativa", style = MaterialTheme.typography.headlineSmall)
        EnergyPreferenceCard("Sessão A", first) {}
        EnergyPreferenceCard("Sessão B", second) {}
        rows.forEach { row ->
            Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(row.label, style = MaterialTheme.typography.labelLarge)
                    Text("A · ${row.first}", style = MaterialTheme.typography.titleMedium)
                    Text("B · ${row.second}", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
        EnergyPreferenceCard("Diferença B − A", difference ?: "Comparação de ritmo não conclusiva. Os valores individuais não garantem desempenho equivalente.") {}
        warnings.forEach { Text("Atenção: $it", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error) }
        Text("Taxas em pontos percentuais por hora do tempo decorrido, não energia solar medida. Nenhuma leitura ausente é preenchida.", style = MaterialTheme.typography.bodySmall)
    }
}

@Composable private fun EnergyPreferenceCard(title: String, detail: String, body: @Composable () -> Unit) {
    Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(detail, style = MaterialTheme.typography.bodyMedium)
            body()
        }
    }
}

@Composable internal fun EnergySettingsIntro(title: String, status: String, explanation: String) {
    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        EnergyPreferenceCard(title, status) {}
        Text(explanation, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable internal fun EnergySettingsAction(title: String, detail: String, primary: Boolean = false, action: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        if (primary) FilledTonalButton(onClick = action, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text(title) }
        else OutlinedButton(onClick = action, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text(title) }
        Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 8.dp))
    }
}

internal fun MainActivity.addEnergySettingsAction(layout: android.widget.LinearLayout, title: String, detail: String, primary: Boolean = false, action: () -> Unit) {
    layout.addView(energyCompose { EnergySettingsAction(title, detail, primary, action) })
}
