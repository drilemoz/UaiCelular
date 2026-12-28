package alsistemas.uaicelular.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import alsistemas.uaicelular.R

/** Somente apresentação do catálogo local; a Activity continua responsável pelos destinos. */
@Composable internal fun FunctionSearchResults(query: String, results: List<AppFunction>,
    onClear: () -> Unit, onOpen: (AppFunction) -> Unit) {
    val c = MaterialTheme.colorScheme
    val listState = rememberLazyListState()
    LaunchedEffect(query, results.isEmpty()) { if (results.isNotEmpty()) listState.scrollToItem(0) }
    Column(Modifier.fillMaxSize().padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(functionSearchSummary(query, results.size), Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            style = MaterialTheme.typography.labelLarge, color = c.onSurfaceVariant)
        if (results.isEmpty()) {
            LazyColumn(Modifier.weight(1f).fillMaxWidth()) {
                item {
                    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp),
                        color = c.surface, contentColor = c.onSurface) {
                        Column(Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(painterResource(R.drawable.ic_search), null, Modifier.size(32.dp), tint = c.primary)
                            Text("Nenhuma função encontrada", style = MaterialTheme.typography.titleMedium)
                            Text("Tente outro nome ou limpe a pesquisa.", style = MaterialTheme.typography.bodyMedium)
                            if (query.isNotBlank()) OutlinedButton(onClick = onClear) { Text("Limpar pesquisa") }
                        }
                    }
                }
            }
        } else {
            LazyColumn(Modifier.weight(1f).fillMaxWidth(), state = listState,
                verticalArrangement = Arrangement.spacedBy(6.dp), contentPadding = PaddingValues(bottom = 8.dp)) {
                items(results, key = { it.id }) { item ->
                    Surface(Modifier.fillMaxWidth().clickable(role = Role.Button) { onOpen(item) },
                        shape = RoundedCornerShape(18.dp), color = c.surface, contentColor = c.onSurface) {
                        Row(Modifier.heightIn(min = 56.dp).padding(12.dp), verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Surface(shape = RoundedCornerShape(12.dp), color = c.primaryContainer,
                                contentColor = c.onPrimaryContainer) {
                                Icon(painterResource(when (item.area) {
                                    FunctionArea.CONTROL -> R.drawable.ic_phone
                                    FunctionArea.MONITOR -> R.drawable.ic_shield
                                    FunctionArea.BATTERY -> R.drawable.ic_battery
                                    FunctionArea.SETTINGS -> R.drawable.ic_settings
                                }), null, Modifier.padding(10.dp).size(22.dp))
                            }
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
                                Text(functionSearchPath(item), style = MaterialTheme.typography.bodySmall,
                                    color = c.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}
