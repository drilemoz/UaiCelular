package alsistemas.uaicelular.ui

import alsistemas.uaicelular.R
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

@Composable internal fun ControllerHeaderContent(
    state: ControllerHeaderState, onChoose: () -> Unit, onRename: () -> Unit,
    onPrimary: () -> Unit, onRefresh: () -> Unit, onDiagnostics: () -> Unit, onDetails: () -> Unit
) {
    val c = MaterialTheme.colorScheme
    var menuOpen by remember { mutableStateOf(false) }
    val idle = state.connection == "idle" || state.connection.isBlank()
    Surface(shape = RoundedCornerShape(20.dp),
        color = if (state.showError) c.errorContainer else c.primaryContainer,
        contentColor = if (state.showError) c.onErrorContainer else c.onPrimaryContainer,
        modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)) {
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val stacked = maxWidth < 290.dp || LocalDensity.current.fontScale > 1.3f
                val statusContent: @Composable () -> Unit = {
                    Row(verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (state.connection == "loading") {
                            CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                        } else Icon(painterResource(R.drawable.ic_phone), null, Modifier.size(22.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            if (!idle) Text(state.title, Modifier.semantics { heading() },
                                style = MaterialTheme.typography.titleSmall)
                            Text(state.status, Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                                style = MaterialTheme.typography.titleSmall)
                        }
                    }
                }
                val actions: @Composable () -> Unit = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (state.disconnectAction) {
                            OutlinedButton(onClick = onPrimary, modifier = Modifier.heightIn(min = 48.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp)) { Text(state.primaryLabel) }
                        } else {
                            Button(onClick = onPrimary, modifier = Modifier.heightIn(min = 48.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp)) { Text(state.primaryLabel) }
                        }
                        Box {
                            IconButton(onClick = { menuOpen = true }) {
                                Icon(painterResource(R.drawable.ic_more_vertical), "Opções do aparelho")
                            }
                            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                                DropdownMenuItem(text = { Text("Escolher outro aparelho") },
                                    leadingIcon = { Icon(painterResource(R.drawable.ic_phone), null) },
                                    onClick = { menuOpen = false; onChoose() })
                                if (!idle) {
                                    DropdownMenuItem(text = { Text("Renomear aparelho") },
                                        leadingIcon = { Icon(painterResource(R.drawable.ic_edit), null) },
                                        onClick = { menuOpen = false; onRename() })
                                    DropdownMenuItem(text = { Text("Atualizar") },
                                        leadingIcon = { Icon(painterResource(R.drawable.ic_refresh), null) },
                                        onClick = { menuOpen = false; onRefresh() })
                                    DropdownMenuItem(text = { Text("Detalhes") },
                                        leadingIcon = { Icon(painterResource(R.drawable.ic_info), null) },
                                        onClick = { menuOpen = false; onDetails() })
                                }
                                DropdownMenuItem(text = { Text("Diagnóstico") },
                                    leadingIcon = { Icon(painterResource(R.drawable.ic_activity), null) },
                                    onClick = { menuOpen = false; onDiagnostics() })
                            }
                        }
                    }
                }
                if (stacked) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        statusContent()
                        actions()
                    }
                } else {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.weight(1f)) { statusContent() }
                        actions()
                    }
                }
            }
            if (!idle) {
                Text(listOf(state.kind, state.updated).filter { it.isNotBlank() }.joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
