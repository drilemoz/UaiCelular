package alsistemas.uaicelular.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import alsistemas.uaicelular.R
import org.json.JSONObject
import java.util.Locale

/** Sessão em andamento direto no Resumo, sem popup intermediário. */
@Composable
internal fun BatterySessionCards(session: JSONObject, title: String, since: String, levels: String,
    duration: String, onInfo: () -> Unit, onChart: () -> Unit, onShare: () -> Unit) {
    fun number(key: String): Double? = if (!session.has(key) || session.isNull(key)) null
        else session.optDouble(key).takeIf { it.isFinite() }
    fun format(value: Double?, pattern: String) = value?.let { pattern.format(Locale.getDefault(), it) } ?: "—"
    val c = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Surface(Modifier.fillMaxWidth(), color = c.secondaryContainer, contentColor = c.onSecondaryContainer,
            shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(start = 12.dp, end = 4.dp, bottom = 8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("$title · $since", Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
                    listOf(Triple(R.drawable.ic_info, "Detalhes da sessão", onInfo),
                        Triple(R.drawable.ic_activity, "Gráficos", onChart),
                        Triple(R.drawable.ic_share, "Compartilhar sessão", onShare)).forEach { (icon, label, action) ->
                        IconButton(onClick = action) { Icon(painterResource(icon), label, Modifier.size(20.dp)) }
                    }
                }
                Text("$levels · $duration", style = MaterialTheme.typography.bodyMedium)
            }
        }
        val tiles = listOf(
            Triple("Ritmo", format(number("forecastRatePercentHour"), "%.1f p.p./h"), R.drawable.ic_activity),
            Triple("Corrente média", format(number("meanCurrentMa"), "%.0f mA"), R.drawable.ic_power),
            Triple("Temp. máxima", format(number("maxTemperatureC"), "%.1f °C"), R.drawable.ic_thermometer),
            Triple("Cobertura", format(number("coveragePercent"), "%.0f%%"), R.drawable.ic_shield))
        val padding = if (tallScreen()) 14.dp else 8.dp
        tiles.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { (label, value, icon) ->
                    Surface(Modifier.weight(1f), color = c.surfaceVariant, shape = RoundedCornerShape(18.dp)) {
                        Row(Modifier.padding(horizontal = 10.dp, vertical = padding),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(color = c.primaryContainer, contentColor = c.onPrimaryContainer,
                                shape = RoundedCornerShape(12.dp)) {
                                Icon(painterResource(icon), null, Modifier.padding(6.dp).size(20.dp))
                            }
                            Column {
                                Text(label, style = MaterialTheme.typography.bodySmall)
                                Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }
}
