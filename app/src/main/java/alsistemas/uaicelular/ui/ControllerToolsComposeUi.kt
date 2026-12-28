package alsistemas.uaicelular.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.style.TextAlign

/** Presentation only; callbacks and pairing checks belong to the existing controller. */
internal data class ControllerToolTile(
    val icon: Int, val title: String, val subtitle: String, val onClick: () -> Unit
)

@Composable
internal fun ControllerToolsContent(groups: List<Pair<String, List<ControllerToolTile>>>, paired: Boolean) {
    val c = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Funcionalidades", Modifier.weight(1f).semantics { heading() }, style = MaterialTheme.typography.titleLarge)
            Text("${groups.sumOf { it.second.size }} recursos", style = MaterialTheme.typography.labelMedium, color = c.onSurfaceVariant)
        }
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val columns = ControllerGridPolicy.columns(maxWidth.value, LocalDensity.current.fontScale)
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                groups.forEach { (title, tiles) ->
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
                        tiles.chunked(columns).forEach { items ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items.forEach { tile ->
                                    ControllerToolCard(tile, Modifier.weight(1f), compact = columns == 4, paired = paired)
                                }
                                repeat(columns - items.size) { Spacer(Modifier.weight(1f)) }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ControllerToolCard(tile: ControllerToolTile, modifier: Modifier, compact: Boolean, paired: Boolean) {
    val c = MaterialTheme.colorScheme
    Surface(onClick = tile.onClick, modifier = modifier.heightIn(min = if (compact) 76.dp else 96.dp)
        .semantics {
            contentDescription = listOfNotNull(tile.title, tile.subtitle.takeIf { it.isNotBlank() },
                if (!paired) "Conectar aparelho para usar" else null).joinToString(". ")
        },
        shape = RoundedCornerShape(16.dp), color = c.surface, contentColor = c.onSurface,
        border = androidx.compose.foundation.BorderStroke(1.dp, c.outline.copy(alpha = 0.22f))) {
        Column(Modifier.fillMaxWidth().padding(horizontal = if (compact) 3.dp else 12.dp,
            vertical = if (compact) 8.dp else 12.dp),
            horizontalAlignment = if (compact) Alignment.CenterHorizontally else Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Surface(shape = RoundedCornerShape(12.dp), color = c.primaryContainer, contentColor = c.onPrimaryContainer) {
                Box(Modifier.size(if (compact) 34.dp else 40.dp), contentAlignment = Alignment.Center) {
                    Icon(painterResource(tile.icon), contentDescription = null, modifier = Modifier.size(22.dp))
                }
            }
            Text(tile.title, style = if (compact) MaterialTheme.typography.labelMedium else MaterialTheme.typography.titleMedium,
                textAlign = if (compact) TextAlign.Center else TextAlign.Start)
            if (!compact && tile.subtitle.isNotBlank()) {
                Text(tile.subtitle, style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant)
            }
        }
    }
}
