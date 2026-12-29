package alsistemas.uaicelular.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import alsistemas.uaicelular.R
import alsistemas.uaicelular.core.SolarUsbReading
import kotlinx.coroutines.delay

@Composable internal fun EnergyNumber(label: String, value: String, change: (String) -> Unit,
    hint: String, invalid: Boolean, decimal: Boolean = false, example: String = "",
    requestFocus: Boolean = false, leadingIcon: Int? = null) {
    val focusRequester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    LaunchedEffect(requestFocus) {
        if (requestFocus) {
            delay(200)
            runCatching { focusRequester.requestFocus() }
            keyboard?.show()
        }
    }
    OutlinedTextField(value = value, onValueChange = change,
        modifier = Modifier.fillMaxWidth().focusRequester(focusRequester),
        label = { Text(label) }, placeholder = { Text(example) }, singleLine = true,
        isError = invalid, supportingText = { Text(hint) },
        keyboardOptions = KeyboardOptions(keyboardType = if (decimal) KeyboardType.Decimal else KeyboardType.Number),
        leadingIcon = leadingIcon?.let { { Icon(painter = androidx.compose.ui.res.painterResource(it), contentDescription = null) } },
        shape = RoundedCornerShape(18.dp))
}

@Composable private fun EnergyQuickChips(title: String, values: List<String>, selected: String?,
    onPick: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, style = MaterialTheme.typography.labelLarge)
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            values.forEach { value ->
                FilterChip(selected = selected == value, onClick = { onPick(value) }, label = { Text(value) })
            }
        }
    }
}

@Composable internal fun EnergyChoice(label: String, options: List<Pair<String, String>>, selected: String,
    onSelect: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth()) {
        Text(label, style = MaterialTheme.typography.labelLarge)
        Box(Modifier.fillMaxWidth()) {
            OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                Text(options.firstOrNull { it.first == selected }?.second ?: "Selecionar", Modifier.weight(1f))
                Text("▾")
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                options.forEach { (key, title) ->
                    DropdownMenuItem(text = { Text(if (key == selected) "✓  $title" else title) },
                        onClick = { expanded = false; onSelect(key) })
                }
            }
        }
    }
}

/** Opções lado a lado; em tela estreita ou fonte grande passam para duas colunas. */
@Composable private fun EnergyIconChoice(label: String, options: List<Triple<String, String, Int>>, selected: String,
    onSelect: (String) -> Unit) {
    val c = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, style = MaterialTheme.typography.labelLarge)
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val columns = if (maxWidth >= 260.dp && LocalDensity.current.fontScale <= 1.3f) options.size else 2
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                options.chunked(columns).forEach { chunk ->
                    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        chunk.forEach { (key, title, icon) ->
                            val chosen = key == selected
                            Surface(selected = chosen, onClick = { onSelect(key) },
                                modifier = Modifier.weight(1f).fillMaxHeight().heightIn(min = 72.dp),
                                shape = RoundedCornerShape(18.dp),
                                color = if (chosen) c.primary else c.surfaceVariant,
                                contentColor = if (chosen) c.onPrimary else c.onSurfaceVariant) {
                                Column(Modifier.padding(horizontal = 4.dp, vertical = 10.dp),
                                    horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(androidx.compose.ui.res.painterResource(icon), null, Modifier.size(28.dp))
                                    Text(title, style = MaterialTheme.typography.labelMedium,
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                                }
                            }
                        }
                        repeat(columns - chunk.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }
    }
}

@Composable internal fun EnergyFormActions(title: String, valid: Boolean, cancel: () -> Unit, submit: () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        TextButton(onClick = cancel, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("Cancelar") }
        Button(onClick = submit, enabled = valid, modifier = Modifier.weight(1.4f).heightIn(min = 48.dp)) { Text(title) }
    }
}

@Composable internal fun EnergyStartForm(kind: String, title: String, cancel: () -> Unit, remote: Boolean,
    start: (String, Int, Int, String) -> Unit) {
    var sky by remember { mutableStateOf("forte") }
    var screen by remember { mutableStateOf("NAO_INFORMADA") }
    var watts by remember { mutableStateOf("") }
    var minutes by remember { mutableStateOf("120") }
    var customDuration by remember { mutableStateOf(false) }
    val duration = if (kind == "AUTO") 0 else EnergyFormPolicy.integer(minutes, 1..1440)
    val panel = if (kind != "SOLAR" || watts.isBlank()) 0 else EnergyFormPolicy.integer(watts, 0..200)
    val maxForm = (androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp * 0.68f).dp
    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      // Só as opções rolam; Cancelar e Iniciar ficam sempre visíveis.
      Column(Modifier.heightIn(max = maxForm).verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Surface(color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer, shape = RoundedCornerShape(16.dp)) {
                Icon(androidx.compose.ui.res.painterResource(when (kind) {
                    "SOLAR" -> R.drawable.ic_sun
                    "ELECTRIC" -> R.drawable.ic_plug
                    "DISCHARGE" -> R.drawable.ic_battery
                    else -> R.drawable.ic_battery_charging
                }), null, Modifier.padding(10.dp).size(26.dp))
            }
            Text(title, style = MaterialTheme.typography.titleLarge)
        }
        Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surfaceContainerLow) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(if (remote) "Aparelho remoto" else "Este aparelho", style = MaterialTheme.typography.labelLarge)
                Text(if (remote) "Requer Monitorado ativo e pareamento." else "Coleta contínua local e registro no histórico deste celular.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (kind == "SOLAR") {
            EnergyIconChoice("Condição do céu", listOf(Triple("forte", "Sol forte", R.drawable.ic_sun),
                Triple("parcial", "Parcial", R.drawable.ic_sun_cloud), Triple("nublado", "Nublado", R.drawable.ic_cloud),
                Triple("chuva", "Chuva", R.drawable.ic_rain)), sky) { sky = it }
            EnergyNumber("Painel nominal (W)", watts, { watts = it }, "Opcional · 0 a 200 W, valor declarado", panel == null,
                example = "20", requestFocus = false, leadingIcon = R.drawable.ic_power)
            EnergyQuickChips("Sugestões rápidas", listOf("5", "6", "8", "10", "15", "20", "25", "30"),
                watts.takeIf { it in listOf("5", "6", "8", "10", "15", "20", "25", "30") }) { watts = it }
        }
        if (kind != "AUTO") {
            Row(Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Text("Duração", style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                TextButton(onClick = { if (customDuration) { customDuration = false; minutes = "120" } else customDuration = true }) {
                    Text(if (customDuration) "Durações rápidas" else "Personalizar")
                }
            }
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val columns = if (maxWidth >= 240.dp && LocalDensity.current.fontScale <= 1.3f) 4 else 2
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    listOf(15, 30, 60, 120).chunked(columns).forEach { values ->
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            values.forEach { value -> FilterChip(selected = minutes == value.toString(),
                                onClick = { minutes = value.toString(); customDuration = false }, label = { Text(if (minutes == value.toString()) "✓ ${value}m" else "${value}m",
                                    Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center) },
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp)) }
                        }
                    }
                }
            }
            if (customDuration || minutes !in listOf("15", "30", "60", "120"))
                EnergyNumber("Duração personalizada (min)", minutes, { minutes = it }, "1 a 1440 minutos", duration == null,
                    requestFocus = kind != "SOLAR", leadingIcon = R.drawable.ic_clock)
            EnergyIconChoice("Condição da tela", listOf(Triple("NAO_INFORMADA", "Não informar", R.drawable.ic_info),
                Triple("ACESA", "Acesa", R.drawable.ic_sun), Triple("APAGADA", "Apagada", R.drawable.ic_moon)), screen) { screen = it }
        } else Text("Finaliza ao atingir 100% ou após desconexão confirmada.", style = MaterialTheme.typography.bodyMedium)
      }
        EnergyFormActions("Iniciar teste", duration != null && panel != null, cancel) {
            if (duration != null && panel != null) start(if (kind == "SOLAR") sky else "", panel, duration, screen)
        }
    }
}

@Composable internal fun EnergySolarForm(cancel: () -> Unit, save: (SolarUsbReading) -> Unit) {
    var input by remember { mutableStateOf("") }
    var output by remember { mutableStateOf("") }
    var amps by remember { mutableStateOf("") }
    var minutes by remember { mutableStateOf("0") }
    val vIn = EnergyFormPolicy.decimal(input, 0.0..36.0)
    val vOut = EnergyFormPolicy.decimal(output, 4.5..5.5)
    val aOut = EnergyFormPolicy.decimal(amps, 0.0..5.0)
    val duration = EnergyFormPolicy.integer(minutes, 0..240)
    val reading = if (vIn != null && vOut != null && aOut != null && duration != null)
        SolarUsbReading(vIn, vOut, aOut, duration) else null
    Column(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Leitura solar manual", style = MaterialTheme.typography.headlineSmall)
        Text("Copie os valores do visor do XL4015. O celular não lê esse módulo automaticamente.", style = MaterialTheme.typography.bodyMedium)
        EnergyNumber("Entrada IN (V)", input, { input = it }, "0 a 36 V", input.isNotBlank() && vIn == null,
            true, "20,30", requestFocus = true, leadingIcon = R.drawable.ic_power)
        EnergyNumber("Saída OUT (V)", output, { output = it }, "4,5 a 5,5 V", output.isNotBlank() && vOut == null,
            true, "5,10", leadingIcon = R.drawable.ic_battery_charging)
        EnergyNumber("Corrente OUT (A)", amps, { amps = it }, "0 a 5 A", amps.isNotBlank() && aOut == null,
            true, "0,73", leadingIcon = R.drawable.ic_activity)
        EnergyNumber("Duração (min)", minutes, { minutes = it }, "0 a 240 · 0 registra apenas a leitura", duration == null,
            leadingIcon = R.drawable.ic_clock)
        if (reading != null) Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(24.dp)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Resumo calculado", style = MaterialTheme.typography.labelLarge)
                Text("%.2f W".format(reading.powerW), style = MaterialTheme.typography.headlineMedium)
                Text(if (duration == 0) "Somente registro instantâneo" else "Energia estimada: %.2f Wh".format(reading.estimatedWh),
                    style = MaterialTheme.typography.bodyMedium)
            }
        }
        Text("Wh é uma estimativa de potência mantida pelo tempo informado, não a produção total do painel.", style = MaterialTheme.typography.bodySmall)
        EnergyFormActions("Registrar leitura", reading != null, cancel) { reading?.let(save) }
    }
}

@Composable internal fun EnergyHistoryFilters(kinds: List<Pair<String, String>>, kind: String, period: String,
    onKind: (String) -> Unit, onPeriod: (String) -> Unit, reset: () -> Unit) {
    val periods = listOf("ALL" to "Tudo", "7" to "7 dias", "30" to "30 dias", "90" to "90 dias")
    val active = kind != "ALL" || period != "ALL"
    Column(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            Text("Histórico", Modifier.weight(1f), style = MaterialTheme.typography.headlineSmall)
            EnergyFilterMenu(alsistemas.uaicelular.R.drawable.ic_energy_filter, "Tipo de sessão", kinds, kind, onKind)
            EnergyFilterMenu(alsistemas.uaicelular.R.drawable.ic_energy_calendar, "Período", periods, period, onPeriod)
        }
        Text("${kinds.firstOrNull { it.first == kind }?.second ?: "Todos"} · ${periods.firstOrNull { it.first == period }?.second ?: "Tudo"}",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (active) TextButton(onClick = reset) { Text("Limpar filtros") }
    }
}

@Composable private fun EnergyFilterMenu(icon: Int, label: String, options: List<Pair<String, String>>, selected: String,
    onSelect: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val current = options.firstOrNull { it.first == selected }?.second.orEmpty()
    Box {
        FilledTonalIconButton(onClick = { expanded = true }, colors = IconButtonDefaults.filledTonalIconButtonColors()) {
            Icon(painter = androidx.compose.ui.res.painterResource(icon), contentDescription = label)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            if (current.isNotBlank()) DropdownMenuItem(text = { Text(current) }, onClick = {}, enabled = false)
            options.forEach { (key, title) ->
                DropdownMenuItem(text = { Text(if (key == selected) "✓  $title" else title) },
                    onClick = { expanded = false; onSelect(key) })
            }
        }
    }
}
