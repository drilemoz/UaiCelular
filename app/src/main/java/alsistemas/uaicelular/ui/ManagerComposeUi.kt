package alsistemas.uaicelular.ui

import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import alsistemas.uaicelular.R
import alsistemas.uaicelular.core.SettingsStore

/** Presentation only. Managers supply their existing state and callbacks. */
internal fun ComponentActivity.managerCompose(dark: Boolean, body: @Composable () -> Unit): ComposeView =
    ComposeView(this).apply {
        setViewTreeLifecycleOwner(this@managerCompose)
        setViewTreeViewModelStoreOwner(this@managerCompose)
        setViewTreeSavedStateRegistryOwner(this@managerCompose)
        setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
        val amoled = SettingsStore.theme(this@managerCompose) == "amoled"
        setContent {
            MaterialTheme(colorScheme = appComposeColorScheme(dark, amoled), typography = appComposeTypography, shapes = appComposeShapes) { body() }
        }
    }

@Composable internal fun ManagerTitle(title: String, subtitle: String) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface)
        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable internal fun ManagerInfo(title: String, detail: String, note: String = "", iconRes: Int = R.drawable.ic_info) {
    val colors = MaterialTheme.colorScheme
    Surface(Modifier.fillMaxWidth(), color = colors.primaryContainer, contentColor = colors.onPrimaryContainer,
        shape = RoundedCornerShape(24.dp)) {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
            Icon(painterResource(iconRes), null, Modifier.size(24.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(detail, style = MaterialTheme.typography.bodyMedium)
                if (note.isNotBlank()) Text(note, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

internal data class ManagerFileItem(val title: String, val type: String, val date: String,
    val iconRes: Int, val duplicate: Boolean, val partial: Boolean, val selected: Boolean,
    val onOpen: () -> Unit, val onSelect: () -> Unit, val onMore: () -> Unit)

@OptIn(ExperimentalFoundationApi::class)
@Composable private fun ManagerFileCard(item: ManagerFileItem, selecting: Boolean, grid: Boolean, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(modifier, shape = RoundedCornerShape(20.dp),
        color = if (item.selected) colors.secondaryContainer else colors.surfaceContainerLow,
        contentColor = if (item.selected) colors.onSecondaryContainer else colors.onSurface) {
        Column(Modifier.fillMaxWidth().combinedClickable(role = Role.Button,
            onClick = item.onOpen, onLongClick = item.onSelect, onLongClickLabel = "Selecionar")
            .padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(shape = CircleShape, color = colors.primaryContainer, contentColor = colors.onPrimaryContainer) {
                    Box(Modifier.size(40.dp), contentAlignment = Alignment.Center) {
                        Icon(painterResource(item.iconRes), null, Modifier.size(22.dp))
                    }
                }
                if (!grid) Column(Modifier.weight(1f)) { FileText(item) }
                else Spacer(Modifier.weight(1f))
                if (selecting) Checkbox(checked = item.selected, onCheckedChange = { item.onMore() })
                else if (!grid) IconButton(onClick = item.onMore) {
                    Icon(painterResource(R.drawable.ic_more_vertical), "Opções de ${item.title}")
                }
            }
            if (grid) FileText(item)
        }
    }
}

@Composable private fun FileText(item: ManagerFileItem) {
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(item.title, style = MaterialTheme.typography.titleSmall)
        Text(item.type, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
        if (item.date.isNotBlank()) Text(item.date, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
        if (item.duplicate) Text("Nome repetido", style = MaterialTheme.typography.labelMedium, color = colors.error)
        if (item.partial) Text("Download interrompido", style = MaterialTheme.typography.labelMedium, color = colors.primary)
    }
}

@Composable internal fun ManagerFileList(items: List<ManagerFileItem>, selecting: Boolean, grid: Boolean, empty: String) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (items.isEmpty()) ManagerInfo(empty, "Confira a pasta ou o termo pesquisado.")
        else if (!grid) items.forEach { ManagerFileCard(it, selecting, false, Modifier.fillMaxWidth()) }
        else items.chunked(2).forEach { pair ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pair.forEach { ManagerFileCard(it, selecting, true, Modifier.weight(1f)) }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable internal fun ManagerAppCard(title: String, packageName: String, bitmap: Bitmap?, favorite: Boolean,
    onDetails: () -> Unit, onOpen: () -> Unit, onStop: () -> Unit, onFavorite: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), color = colors.surfaceContainerLow, contentColor = colors.onSurface) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = CircleShape, color = colors.primaryContainer) {
                    Box(Modifier.size(44.dp), contentAlignment = Alignment.Center) {
                        if (bitmap != null && !bitmap.isRecycled) Image(bitmap.asImageBitmap(), null, Modifier.size(36.dp))
                        else Icon(painterResource(R.drawable.ic_phone), null, Modifier.size(24.dp), tint = colors.onPrimaryContainer)
                    }
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(title, style = MaterialTheme.typography.titleMedium)
                    Text(packageName, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                }
                IconButton(onClick = onFavorite) {
                    Icon(painterResource(if (favorite) R.drawable.ic_manager_star_filled else R.drawable.ic_manager_star),
                        if (favorite) "Remover dos favoritos" else "Adicionar aos favoritos", tint = colors.primary)
                }
            }
            OutlinedButton(onClick = onDetails, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Detalhes") }
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                if (maxWidth < 260.dp || LocalDensity.current.fontScale > 1.25f) {
                    Column {
                        TextButton(onClick = onOpen, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Abrir") }
                        TextButton(onClick = onStop, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                            colors = ButtonDefaults.textButtonColors(contentColor = colors.error)) { Text("Parar via ADB") }
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = onOpen, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("Abrir") }
                        TextButton(onClick = onStop, modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                            colors = ButtonDefaults.textButtonColors(contentColor = colors.error)) { Text("Parar via ADB") }
                    }
                }
            }
        }
    }
}
