package alsistemas.uaicelular.ui

import android.app.AlertDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PersistableBundle
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import br.dev.alsistemas.core.CorePolicy
import br.dev.alsistemas.core.CoreStore
import alsistemas.uaicelular.BuildConfig
import alsistemas.uaicelular.R
import alsistemas.uaicelular.updates.UpdateRules
import alsistemas.uaicelular.updates.UpdatePreferences
import alsistemas.uaicelular.core.SettingsStore
import java.time.Year
import kotlin.concurrent.thread

internal fun MainActivity.coreName(): String = applicationInfo.loadLabel(packageManager).toString()
internal fun MainActivity.coreWeb(url: String) {
    if (!CorePolicy.safeHttps(url)) return
    runCatching { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
        .onFailure { Toast.makeText(this, "Nenhum aplicativo disponível para abrir o link.", Toast.LENGTH_SHORT).show() }
}
internal fun MainActivity.coreMail(subject: String = "Contato") {
    val email = CoreStore(this).contacts.getString("email")
    runCatching { startActivity(Intent(Intent.ACTION_SENDTO, Uri.fromParts("mailto", email, null)).putExtra(Intent.EXTRA_SUBJECT, "$subject · ${coreName()}")) }
        .onFailure { Toast.makeText(this, "Nenhum aplicativo de e-mail disponível.", Toast.LENGTH_SHORT).show() }
}
internal fun MainActivity.copyCorePix() {
    val clip = ClipData.newPlainText("Chave Pix", CoreStore(this).pixKey)
    if (Build.VERSION.SDK_INT >= 33) clip.description.extras = PersistableBundle().apply {
        putBoolean(android.content.ClipDescription.EXTRA_IS_SENSITIVE, true)
    }
    (getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(clip)
    Toast.makeText(this, "Chave Pix copiada.", Toast.LENGTH_SHORT).show()
}
private fun MainActivity.copyCorePayload(payload: String) {
    (getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(ClipData.newPlainText("Pix Copia e Cola", payload))
    Toast.makeText(this, "Código Pix copiado.", Toast.LENGTH_SHORT).show()
}
@Composable private fun CorePixQr(payload: String) {
    val bitmap = remember(payload) {
        val matrix = com.google.zxing.qrcode.QRCodeWriter().encode(payload, com.google.zxing.BarcodeFormat.QR_CODE, 480, 480)
        android.graphics.Bitmap.createBitmap(480, 480, android.graphics.Bitmap.Config.ARGB_8888).apply {
            val pixels = IntArray(480 * 480) { i -> if (matrix[i % 480, i / 480]) android.graphics.Color.BLACK else android.graphics.Color.WHITE }
            setPixels(pixels, 0, 480, 0, 0, 480, 480)
        }
    }
    AndroidView(factory = { ctx -> ImageView(ctx).apply { contentDescription = "QR Code Pix" } },
        update = { it.setImageBitmap(bitmap) }, modifier = Modifier.size(200.dp))
}
private fun MainActivity.shareCorePix() {
    val store = CoreStore(this)
    startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain")
        .putExtra(Intent.EXTRA_TEXT, "Apoio voluntário · ${store.organization.getString("name")}\nChave Pix (e-mail): ${store.pixKey}\n${store.portal}"), "Compartilhar apoio"))
}
@Composable private fun MainActivity.CoreIdentity(subtitle: String) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        AndroidView(factory = { ctx -> ImageView(ctx).apply { setImageDrawable(applicationInfo.loadIcon(packageManager)); contentDescription = null } }, modifier = Modifier.size(52.dp))
        Column(Modifier.weight(1f)) {
            Text(coreName(), style = MaterialTheme.typography.titleLarge)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
@Composable private fun CorePanel(title: String, body: @Composable ColumnScope.() -> Unit) {
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surfaceContainer) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            body()
        }
    }
}
@Composable private fun CoreAction(title: String, icon: Int, modifier: Modifier = Modifier, action: () -> Unit) {
    FilledTonalButton(onClick = action, modifier = modifier.heightIn(min = 48.dp), contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)) {
        Icon(painterResource(icon), null, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text(title, style = MaterialTheme.typography.labelMedium)
    }
}
@Composable private fun CorePair(a: String, ai: Int, actionA: () -> Unit, b: String, bi: Int, actionB: () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        CoreAction(a, ai, Modifier.weight(1f), actionA); CoreAction(b, bi, Modifier.weight(1f), actionB)
    }
}
internal fun MainActivity.corePopup(title: String, body: @Composable (close: () -> Unit) -> Unit): AlertDialog {
    val (wrapper, layout) = dialogWrapper()
    lateinit var dialog: AlertDialog
    layout.addView(energyCompose {
        Column(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge)
            body { dialog.dismiss() }
        }
    })
    dialog = themedPopup(this).setView(wrapper).create()
    return showManagedDialog(dialog)
}
internal fun MainActivity.showCoreDonation() {
    val store = CoreStore(this)
    corePopup("Apoiar o projeto") { close ->
        CoreIdentity(store.organization.getString("name"))
        Text(store.donations.getString("message"))
        Text("Apoio voluntário, sem valor mínimo ou bloqueio de recursos.", style = MaterialTheme.typography.bodySmall)
        CorePanel("Chave Pix · e-mail") {
            Text(store.pixKey, style = MaterialTheme.typography.bodyLarge)
            CorePair("Copiar chave", R.drawable.ic_copy, { copyCorePix() }, "Compartilhar", R.drawable.ic_share, { shareCorePix() })
            Text("Esta é a chave Pix, não um código Pix Copia e Cola. Confira o destinatário no banco.", style = MaterialTheme.typography.bodySmall)
            val payload = store.pixPayload
            if (payload == null) Text("QR Code e código de pagamento ainda não configurados.", style = MaterialTheme.typography.bodySmall)
            else {
                CorePixQr(payload)
                CoreAction("Pix Copia e Cola", R.drawable.ic_copy, Modifier.fillMaxWidth()) { copyCorePayload(payload) }
            }
        }
        CorePair("Apoiadores", R.drawable.ic_user, { close(); showCoreSupporters() }, "WhatsApp", R.drawable.ic_message, { coreWeb(store.contacts.getString("whatsappUrl")) })
        CoreAction("Portal AL Sistemas", R.drawable.ic_info, Modifier.fillMaxWidth()) { coreWeb(store.portal) }
        TextButton(onClick = close, modifier = Modifier.fillMaxWidth()) { Text("Fechar") }
    }
}
internal fun MainActivity.showCoreSupporters() {
    val store = CoreStore(this)
    corePopup("Mural de apoiadores") { close ->
        val entries = store.supporters()
        if (entries.isEmpty()) Text("Seja um dos primeiros a apoiar nossos projetos e fazer parte dessa história.")
        entries.forEach { item ->
            CorePanel(if (item.optBoolean("anonymous")) "Apoiador anônimo" else item.optString("name").ifBlank { "Apoiador" }) {
                Text(if (item.optString("projectId").isBlank()) "AL Sistemas" else coreName())
                Text(if (item.optBoolean("messageAuthorized")) item.optString("message").take(500).ifBlank { "Obrigado pelo apoio!" } else "Obrigado pelo apoio!")
                if (item.optBoolean("dateAuthorized") && !item.optBoolean("anonymous")) Text(item.optString("date").take(40))
            }
        }
        CorePair("Apoiar", R.drawable.ic_battery_charging, { close(); showCoreDonation() }, "Fechar", R.drawable.ic_energy_close, close)
    }
}
internal fun MainActivity.showCoreApplications() {
    val store = CoreStore(this)
    corePopup("Outros projetos") { close ->
        if (store.applications().isEmpty()) Text("Conheça os projetos e downloads oficiais no portal da AL Sistemas. O catálogo integrado ainda não está disponível.")
        store.applications().forEach { item ->
            CorePanel(item.getString("name")) {
                Icon(painterResource(R.drawable.ic_phone), null, Modifier.size(24.dp))
                Text(item.optString("description"))
                Text(listOf(item.optString("platform"), item.optString("version")).filter { it.isNotBlank() }.joinToString(" · "), style = MaterialTheme.typography.bodySmall)
                if (CorePolicy.safeHttps(item.optString("url"))) CoreAction("Conhecer", R.drawable.ic_info, Modifier.fillMaxWidth()) { coreWeb(item.optString("url")) }
                if (CorePolicy.safeHttps(item.optString("downloadUrl"))) CoreAction("Download oficial", R.drawable.ic_folder_download, Modifier.fillMaxWidth()) { coreWeb(item.optString("downloadUrl")) }
            }
        }
        CorePair("Portal", R.drawable.ic_info, { coreWeb(store.portal) }, "Fechar", R.drawable.ic_energy_close, close)
    }
}
internal fun MainActivity.showCoreAnnouncements() {
    val store = CoreStore(this)
    corePopup("Comunicados") { close ->
        var entries by remember { mutableStateOf(store.announcements(BuildConfig.VERSION_CODE)) }
        var disabled by remember { mutableStateOf(store.optionalDisabled) }
        var status by remember { mutableStateOf(store.status()) }
        var loading by remember { mutableStateOf(false) }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Dispensar avisos opcionais", Modifier.weight(1f)); Switch(checked = disabled, onCheckedChange = { disabled = it; store.optionalDisabled = it })
        }
        if (entries.isEmpty()) Text("Nenhum comunicado disponível.")
        entries.forEach { item ->
            CorePanel(item.getString("title")) {
                var unread by remember(item.getString("id")) { mutableStateOf(store.unread(item)) }
                Text(item.optString("type", "Informação") + if (unread) " · Não lido" else " · Lido", style = MaterialTheme.typography.bodySmall)
                Text(item.getString("message"))
                if (CorePolicy.safeHttps(item.optString("url"))) CoreAction("Saiba mais", R.drawable.ic_info, Modifier.fillMaxWidth()) { store.read(item); unread = false; coreWeb(item.optString("url")) }
                CorePair("Marcar lido", R.drawable.ic_info, { store.read(item); unread = false }, "Dispensar", R.drawable.ic_energy_close, { store.dismiss(item); entries = store.announcements(BuildConfig.VERSION_CODE) })
            }
        }
        Text(status, style = MaterialTheme.typography.bodySmall)
        if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
        OutlinedButton(enabled = !loading && store.endpoint.isNotBlank(), onClick = {
            loading = true
            thread { val result = store.refresh(true); runOnUiThread { if (!isDestroyed) { status = result; entries = store.announcements(BuildConfig.VERSION_CODE); loading = false } } }
        }, modifier = Modifier.fillMaxWidth()) { Text("Sincronizar informações") }
        TextButton(onClick = close, modifier = Modifier.fillMaxWidth()) { Text("Fechar") }
    }
}
internal fun MainActivity.showCoreWelcome(store: CoreStore) {
    val dialog = corePopup("Bem-vindo!") { close ->
        CoreIdentity(store.organization.getString("name"))
        Text("Este projeto é desenvolvido de forma independente por ${store.developer.getString("name")}, através da ${store.organization.getString("name")}.")
        if (store.welcomeMessage().isNotBlank()) Text(store.welcomeMessage())
        if (store.flag("donationsEnabled") && !store.optionalDisabled) {
            Text("Se o aplicativo é útil para você, considere apoiar seu desenvolvimento. Qualquer contribuição é voluntária.")
            Text("Chave Pix: ${store.pixKey}")
            CorePair("Copiar Pix", R.drawable.ic_copy, { copyCorePix() }, "Apoiar", R.drawable.ic_battery_charging, { close(); showCoreDonation() })
        }
        Button(onClick = close, modifier = Modifier.fillMaxWidth()) { Text("Continuar") }
    }
    if (dialog.isShowing) { coreAnnouncementShown = true; store.acknowledge(BuildConfig.VERSION_NAME); SettingsStore.markNewsSeen(this, BuildConfig.VERSION_NAME) }
}
internal fun MainActivity.coreAutoNotice() {
    // Do not interrupt remote tools, permission review, battery tests, or other dialogs.
    if (!active || isFinishing || isDestroyed || mode != 5 || batteryRemote || batterySection != "resumo" || activeUiDialog?.isShowing == true) return
    if (alsistemas.uaicelular.core.BatteryLabStore.hasActiveTest(this) ||
        alsistemas.uaicelular.capture.ScreenFrameStore.sharing ||
        alsistemas.uaicelular.capture.CameraFrameStore.isActive()) return
    val store = CoreStore(this)
    val previous = store.previousVersion(SettingsStore.seenNewsVersion(this), BuildConfig.VERSION_NAME)
    when (store.notice(previous, BuildConfig.VERSION_NAME)) {
        CorePolicy.Notice.WELCOME -> showCoreWelcome(store)
        CorePolicy.Notice.UPDATE -> showVersionNews()
        CorePolicy.Notice.NONE -> {
            if (store.optionalDisabled || coreAnnouncementShown) return
            val item = store.announcements(BuildConfig.VERSION_CODE).firstOrNull { store.eligible(it) } ?: return
            val dialog = corePopup(item.getString("title")) { close ->
                Text(item.getString("message"))
                if (CorePolicy.safeHttps(item.optString("url"))) CoreAction("Saiba mais", R.drawable.ic_info, Modifier.fillMaxWidth()) { coreWeb(item.optString("url")) }
                CorePair("Dispensar", R.drawable.ic_energy_close, { store.dismiss(item); close() }, "Continuar", R.drawable.ic_info, close)
            }
            if (dialog.isShowing) { coreAnnouncementShown = true; store.read(item) }
        }
    }
}
@Composable internal fun MainActivity.CoreAboutContent() {
    val store = remember { CoreStore(this) }
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        CorePanel(store.organization.getString("name")) {
            CoreIdentity("Versão ${BuildConfig.VERSION_NAME} · build ${BuildConfig.VERSION_CODE} · ${BuildConfig.BUILD_TYPE}")
            Text("Kotlin · Android / Compose e Views · SDK 36", style = MaterialTheme.typography.bodySmall)
            Text("ABI do aparelho: ${Build.SUPPORTED_ABIS.joinToString()}", style = MaterialTheme.typography.bodySmall)
            Text("${store.developer.getString("name")} · ${store.developer.getString("description")} · ${store.organization.getString("country")}")
        }
        CorePanel("Contatos e projetos") {
            CorePair("Site AL Sistemas", R.drawable.ic_info, { coreWeb(store.portal) }, "Desenvolvedor", R.drawable.ic_user, { coreWeb(store.developer.getString("site")) })
            CorePair("WhatsApp", R.drawable.ic_message, { coreWeb(store.contacts.getString("whatsappUrl")) }, "E-mail", R.drawable.ic_message, { coreMail() })
            CorePair("GitHub", R.drawable.ic_folder_download, { coreWeb("https://github.com/${UpdateRules.REPOSITORY}") }, "Outros apps", R.drawable.ic_phone, { showCoreApplications() })
            CorePair("Sugestões", R.drawable.ic_edit, { coreMail("Sugestão") }, "Problemas", R.drawable.ic_activity, { coreMail("Relato de problema") })
        }
        CorePanel("Apoio e informações") {
            CorePair("Doações", R.drawable.ic_battery_charging, { showCoreDonation() }, "Apoiadores", R.drawable.ic_user, { showCoreSupporters() })
            CoreAction("Copiar chave Pix", R.drawable.ic_copy, Modifier.fillMaxWidth()) { copyCorePix() }
            CoreAction("Comunicados", R.drawable.ic_bell, Modifier.fillMaxWidth()) { showCoreAnnouncements() }
            Text(store.status(), style = MaterialTheme.typography.bodySmall)
        }
        CorePanel("Versões e privacidade") {
            (currentVersionNews + previousVersionNews.take(2)).forEach { (title, detail) ->
                TextButton(onClick = { showVersionNewsDetail(title, detail) }, modifier = Modifier.fillMaxWidth()) { Text(title) }
            }
            CorePair("Histórico", R.drawable.ic_energy_history, { openSettingsSection("news") }, "Atualizações", R.drawable.ic_refresh, { openSettingsSection("updates") })
            CoreAction("Licenças de terceiros", R.drawable.ic_info, Modifier.fillMaxWidth()) {
                val text = assets.open("al_core_licenses.txt").bufferedReader().use { it.readText() }
                corePopup("Licenças de terceiros") { close -> Text(text); TextButton(onClick = close) { Text("Fechar") } }
            }
            Text("As permissões continuam locais e revogáveis. O módulo institucional não envia conteúdo privado. Política pública de privacidade: ainda não configurada.", style = MaterialTheme.typography.bodySmall)
        }
        Text("© ${Year.now().value} ${store.organization.getString("name")} · ${store.developer.getString("name")}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

internal fun MainActivity.initializeInstitutionalCore() {
    val core = CoreStore(this)
    val packageInfo = packageManager.getPackageInfo(packageName, 0)
    val legacyVersion = SettingsStore.seenNewsVersion(this).ifBlank {
        if (packageInfo.lastUpdateTime > packageInfo.firstInstallTime) "Versão anterior não registrada" else ""
    }
    core.previousVersion(legacyVersion, BuildConfig.VERSION_NAME)
    br.dev.alsistemas.core.CoreRefreshJob.schedule(this, core.endpoint.isNotBlank())
    if (core.endpoint.isNotBlank()) thread(name = "AL-Core-foreground") { core.refresh() }
}
