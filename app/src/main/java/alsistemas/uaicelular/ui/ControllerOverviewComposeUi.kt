package alsistemas.uaicelular.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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

/** Bateria, temperatura e rede em um único cartão. [provenance] só existe para dados armazenados. */
@Composable internal fun ControllerOverviewContent(
    freshness: String, provenance: String?, battery: ControllerReading,
    temperature: ControllerReading, network: ControllerReading
) {
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // O título só ocupa espaço quando a leitura não é ao vivo.
        if (provenance != null) Text(freshness, Modifier.semantics { heading() },
            style = MaterialTheme.typography.labelLarge, color = colors.onSurfaceVariant)
        Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(28.dp),
            color = colors.primaryContainer, contentColor = colors.onPrimaryContainer) {
            BoxWithConstraints(Modifier.padding(8.dp)) {
                if (maxWidth < 290.dp || LocalDensity.current.fontScale > 1.2f) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        BatteryReading(battery, Modifier.fillMaxWidth())
                        SideReading(temperature, Modifier.fillMaxWidth())
                        SideReading(network, Modifier.fillMaxWidth())
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        BatteryReading(battery, Modifier.weight(1f))
                        Column(Modifier.weight(1.15f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            SideReading(temperature, Modifier.fillMaxWidth())
                            SideReading(network, Modifier.fillMaxWidth())
                        }
                    }
                }
            }
        }
        provenance?.let {
            Text(it, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
        }
    }
}

@Composable private fun BatteryReading(reading: ControllerReading, modifier: Modifier) {
    val c = MaterialTheme.colorScheme
    Surface(onClick = reading.onDetails, modifier = modifier.heightIn(min = 112.dp),
        shape = RoundedCornerShape(22.dp),
        color = if (reading.warning) c.errorContainer else Color.Transparent,
        contentColor = if (reading.warning) c.onErrorContainer else c.onPrimaryContainer) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(painterResource(reading.icon), contentDescription = null, modifier = Modifier.size(22.dp))
                Text(reading.title, style = MaterialTheme.typography.labelLarge)
            }
            Text(reading.value, style = MaterialTheme.typography.displaySmall)
            Text(reading.detail, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable private fun SideReading(reading: ControllerReading, modifier: Modifier) {
    val c = MaterialTheme.colorScheme
    Surface(onClick = reading.onDetails, modifier = modifier.heightIn(min = 56.dp),
        shape = RoundedCornerShape(18.dp),
        color = if (reading.warning) c.errorContainer else c.surface,
        contentColor = if (reading.warning) c.onErrorContainer else c.onSurface) {
        Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(painterResource(reading.icon), contentDescription = reading.title, modifier = Modifier.size(24.dp))
            Column {
                Text(reading.value, style = MaterialTheme.typography.titleMedium)
                Text(reading.detail, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
