package alsistemas.uaicelular.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/** Apresentação de avisos informativos; não executa nem confirma ações. */
@Composable
internal fun AppNoticeContent(title: String, description: String, icon: Int,
    buttonText: String, onDismiss: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(28.dp),
        color = colors.surface, contentColor = colors.onSurface) {
        Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp),
                color = colors.primaryContainer, contentColor = colors.onPrimaryContainer) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(30.dp))
                    Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineSmall)
                }
            }
            Text(description, modifier = Modifier.padding(horizontal = 4.dp),
                style = MaterialTheme.typography.bodyLarge, color = colors.onSurface)
            Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                Text(buttonText, modifier = Modifier.padding(vertical = 4.dp))
            }
        }
    }
}
