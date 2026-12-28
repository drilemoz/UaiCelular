package alsistemas.uaicelular.ui

import androidx.activity.ComponentActivity
import androidx.compose.runtime.mutableStateOf
import android.content.Intent
import android.content.res.Configuration
import android.content.pm.PackageManager
import android.Manifest
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import alsistemas.uaicelular.core.LocationShareStore
import alsistemas.uaicelular.core.MonitorNotificationPolicy
import alsistemas.uaicelular.core.SettingsStore
import alsistemas.uaicelular.service.LocationShareService
import alsistemas.uaicelular.service.MonitorService
import alsistemas.uaicelular.transport.AuthenticatedAccess
import alsistemas.uaicelular.capture.ScreenFrameStore
import alsistemas.uaicelular.capture.CameraFrameStore

/** Detalhes locais do serviço, abertos somente após toque na notificação. */
class MonitorStatusActivity : ComponentActivity() {
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var container: LinearLayout
    private val snapshot = mutableStateOf<InternalStatusSnapshot?>(null)
    private var visible = false
    private val refresh = object : Runnable {
        override fun run() {
            if (!visible) return
            render()
            handler.postDelayed(this, 5_000L)
        }
    }
    private fun dp(n: Int): Int = (n * resources.displayMetrics.density).toInt()
    private val dark: Boolean get() = when (SettingsStore.theme(this)) {
        "dark", "amoled" -> true
        "system" -> (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
        else -> false
    }
    private val backgroundColor get() = toolPalette().background
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = backgroundColor
        window.navigationBarColor = backgroundColor
        window.decorView.systemUiVisibility = if (dark) 0 else
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        val scroll = ScrollView(this).apply { setBackgroundColor(backgroundColor) }
        container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(16), dp(18), dp(24))
        }
        scroll.addView(container)
        container.addView(managerCompose(dark) {
            snapshot.value?.let { InternalStatusContent(it) {
                startActivity(Intent(this@MonitorStatusActivity, MainActivity::class.java)
                    .putExtra(MainActivity.EXTRA_OPEN_MONITOR, true)
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP))
                finish()
            } }
        })
        setContentView(scroll)
    }
    override fun onResume() {
        super.onResume()
        visible = true
        handler.removeCallbacks(refresh)
        refresh.run()
    }
    override fun onPause() {
        visible = false
        handler.removeCallbacks(refresh)
        super.onPause()
    }
    private fun render() {
        val peers = AuthenticatedAccess.recent()
        val active = MonitorService.isServiceActive && SettingsStore.isMonitorEnabled(this)
        val state = MonitorNotificationPolicy.State(
            serviceActive = active,
            serverReady = MonitorService.isRunning,
            recentAccessCount = peers.size,
            locationActive = LocationShareService.running && LocationShareStore.active(),
            screenActive = ScreenFrameStore.sharing,
            cameraActive = CameraFrameStore.isActive(),
            alertsEnabled = SettingsStore.localHealthAlerts(this) &&
                (Build.VERSION.SDK_INT < 33 || checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED)
        )
        snapshot.value = InternalStatusSnapshot(
            MonitorNotificationPolicy.headline(state), MonitorNotificationPolicy.modules(state),
            peers.map { peer -> InternalAccessRow(peer.name.ifBlank { "Não informado" }.take(48), listOf(
                "IP observado" to peer.address.take(64), "Método informado" to peer.method.take(32),
                "Última consulta" to android.text.format.DateFormat.format("HH:mm:ss", peer.lastSeenMs).toString())) })
    }
}
