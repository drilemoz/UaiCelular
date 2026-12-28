package alsistemas.uaicelular.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/** Presentation only: no polling, commands or permission changes. */
internal data class ControllerReading(
    val icon: Int, val title: String, val value: String, val detail: String,
    val warning: Boolean = false, val onDetails: () -> Unit
)

@Composable internal fun ControllerOverviewContent(
    freshness: String, provenance: String, battery: ControllerReading,
    temperature: ControllerReading, network: ControllerReading
) {
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Informações do aparelho", Modifier.semantics { heading() },
            style = MaterialTheme.typography.titleLarge)
        Text(freshness, style = MaterialTheme.typography.labelLarge, color = colors.onSurfaceVariant)
        ControllerReadingCard(battery, Modifier.fillMaxWidth(), featured = true)
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            if (maxWidth < 340.dp || LocalDensity.current.fontScale > 1.2f) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ControllerReadingCard(temperature, Modifier.fillMaxWidth())
                    ControllerReadingCard(network, Modifier.fillMaxWidth())
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ControllerReadingCard(temperature, Modifier.weight(1f))
                    ControllerReadingCard(network, Modifier.weight(1f))
                }
            }
        }
        Text(provenance, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
    }
}

@Composable private fun ControllerReadingCard(reading: ControllerReading, modifier: Modifier, featured: Boolean = false) {
    val c = MaterialTheme.colorScheme
    val fill = when { reading.warning -> c.errorContainer; featured -> c.primaryContainer; else -> c.surface }
    val ink = when { reading.warning -> c.onErrorContainer; featured -> c.onPrimaryContainer; else -> c.onSurface }
    Surface(onClick = reading.onDetails, modifier = modifier.heightIn(min = 96.dp),
        shape = RoundedCornerShape(if (featured) 30.dp else 22.dp), color = fill, contentColor = ink) {
        Column(Modifier.padding(if (featured) 22.dp else 16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(painterResource(reading.icon), contentDescription = null, modifier = Modifier.size(if (featured) 30.dp else 22.dp))
                Text(reading.title, style = MaterialTheme.typography.labelLarge)
            }
            Text(reading.value, style = if (featured) MaterialTheme.typography.displaySmall else MaterialTheme.typography.headlineSmall)
            Text(reading.detail, style = MaterialTheme.typography.bodyMedium)
            Text("Ver detalhes", style = MaterialTheme.typography.labelMedium)
        }
    }
}
