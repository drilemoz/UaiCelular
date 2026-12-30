package alsistemas.uaicelular.ui
import alsistemas.uaicelular.diagnostics.CrashJournal
import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.os.SystemClock
import alsistemas.uaicelular.service.ConnectionHealthScheduler
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import alsistemas.uaicelular.R
import alsistemas.uaicelular.capture.NotificationCaptureService
import alsistemas.uaicelular.core.RecentDevices
import alsistemas.uaicelular.core.SettingsStore
import alsistemas.uaicelular.security.SecretVault
import alsistemas.uaicelular.service.MonitorService
import alsistemas.uaicelular.transport.AppVersion
import alsistemas.uaicelular.transport.AuthenticatedAccess
import java.net.Inet4Address
import java.net.NetworkInterface
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
/** Interface híbrida: Compose para energia, Views para demais módulos. */
class MainActivity : androidx.activity.ComponentActivity() {
    internal var activeUiDialog: AlertDialog? = null
    internal var remoteCallsDialog: AlertDialog? = null
    internal var pendingLiveNoticeEnable = false
    private val controllerNoticeListener: (String, String) -> Unit = { host, scope -> onControllerNoticeChanged(host, scope) }
    internal val liveNoticePermissionRequest = 9269
    internal val callLogPermissionRequest = 4322
    internal fun darkTheme(): Boolean = AppearancePolicy.isDark(
        SettingsStore.theme(this),
        (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
    )
    internal fun amoledTheme(): Boolean = AppearancePolicy.isAmoled(SettingsStore.theme(this))
    internal val designPalette get() = DesignTokens.palette(
        SettingsStore.theme(this),
        (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
    )
    internal val bg get() = designPalette.background
    internal val surface get() = designPalette.surface
    internal val ink get() = designPalette.text
    internal val dim get() = designPalette.muted
    internal val highlight get() = designPalette.primary
    internal val highlightText get() = designPalette.onPrimary
    internal val lineColor get() = designPalette.outline
    internal val secondaryAccent get() = designPalette.secondary
    internal val fieldColor get() = designPalette.field
    internal lateinit var content: LinearLayout
    internal lateinit var bottomNavigation: LinearLayout
    internal lateinit var permissionsHeadingHost: LinearLayout
    internal lateinit var functionSearchLauncher: android.widget.ImageButton
    internal lateinit var permissionsNoticeHost: LinearLayout
    internal var hidePermissionNoticeForSession = false
    internal val permissionCenterQueue = mutableListOf<List<String>>()
    internal val handler = Handler(Looper.getMainLooper())
    internal val remoteConnection by lazy { RemoteConnectionManager(applicationContext) }
    internal val pairingController = PairingController()
    internal val lastMessageViewedMs = mutableMapOf<String, Long>() // Por escopo do pareamento, só em RAM
    // Dados temporários: não persistir mensagens em Bundle, preferências ou disco.
    internal var messagesData: org.json.JSONObject? = null
    internal var messagesHost = ""
    internal var messagesPairingScope = "" // hash não reversível do host+chave, nunca a chave
    @Volatile internal var messagesAutoRefresh = true // Apenas enquanto a central estiver visível.
    internal var messagesRefreshPending = false // Coalescer eventos durante consulta em voo.
    internal val eventWatcher by lazy { makeForegroundEventWatcher() }
    internal var messagesTab = 0 // 0: SMS; 1: notificações; 2: chamadas; 3: detalhes
    internal var messagesBaselineMs = 0L
    internal var messagesLatestShownMs = 0L
    internal var messagesLoading = false
    internal var messagesError: String? = null
    internal var messagesTechnicalExpanded = false
    internal var messagesExpandedSender: String? = null
    internal var messagesRequestGeneration = 0
    @Volatile
    internal var mode = 5 // 1: controle, 0: monitorado, 3: ajustes, 4: mensagens, 5: bateria (entrada)
    internal var energyOverviewState: androidx.compose.runtime.MutableState<EnergyOverviewFrame>? = null
    internal var energyOverviewKey: EnergyRefreshKey? = null
    internal var batteryRemote = false
    internal var batteryData: org.json.JSONObject? = null
    internal var batteryDataHost = ""
    internal var batteryLoading = false
    internal var batteryError: String? = null
    internal var batteryRequestGeneration = 0
    internal var batterySection = "resumo"
    internal var pendingBatteryCsv: String? = null // Somente até o seletor de arquivo retornar
    internal var batteryHistoryType = "ALL"
    internal var batteryHistoryPeriod = "ALL"
    internal var settingsSection = "home"
    internal val settingsHubState = androidx.compose.runtime.mutableStateOf(SettingsHubState())
    internal var updatePollingUntilMs = 0L
    internal var updatePollingBusy = false
    internal var localUpdateCheckBusy = false
    private val foregroundUpdates by lazy { ForegroundUpdateSession(this) }
    internal val remoteUpdateStatusPoller = Runnable { pollRemoteUpdateOnce() }
    private var settingsReturnMode = 5
    internal val cameraPermissionRequest = 4317
    internal val qrScanRequest = 4318
    internal val screenCaptureRequest = 4319
    private val notificationPermissionRequest = 101
    internal val phoneNumberPermissionRequest = 103
    internal val smsReadPermissionRequest = 104
    internal val smsSendPermissionRequest = 105
    internal val smsReceivePermissionRequest = 106
    internal val smsSimPermissionRequest = 107
    internal val audioPermissionRequest = 108
    @Volatile internal var active = false
    private val serviceRecovery = AuthorizedServiceRecovery()
    // Mantém o conteúdo e a posição de rolagem intactos quando nenhum estado mudou.
    internal var displayedMonitorState: MonitorUiRefreshPolicy.State? = null
    private var firstResume = true
    private var skipCoreNotice = false
    internal var coreAnnouncementShown = false
    private var recoveryRedirected = false
    internal var crashNoticeHost: LinearLayout? = null
    private val visibleBatteryHistory by lazy { VisibleBatteryHistory(this) }
    private val batteryPoller = object : Runnable {
        override fun run() {
            if (active && mode == 5) {
                if (batteryRemote) queryBatteryReport() else refreshLocalEnergyOverview()
                handler.postDelayed(this, 30_000L)
            }
        }
    }
    private val monitorUiInvalidation = Runnable {
        if (active && !isFinishing && !isDestroyed && mode == 0) refreshMonitorIfChanged()
    }
    internal var remoteActionsUiCache: Pair<RemoteActionsRenderKey, LinearLayout>? = null
    internal var resultBox: LinearLayout? = null
    companion object {
        const val EXTRA_OPEN_MONITOR = "alsistemas.uaicelular.OPEN_MONITOR"
        const val EXTRA_OPEN_BATTERY = "alsistemas.uaicelular.OPEN_BATTERY"
        const val EXTRA_OPEN_UPDATES = "alsistemas.uaicelular.OPEN_UPDATES"
        const val EXTRA_OPEN_MESSAGES = "alsistemas.uaicelular.OPEN_MESSAGES"
        const val EXTRA_OPEN_CALLS = "alsistemas.uaicelular.OPEN_CALLS"
        const val EXTRA_NOTICE_SCOPE = "alsistemas.uaicelular.NOTICE_SCOPE"
    }
    // Alpha.53: acesso autenticado permanece visível no cartão Monitorado e na
    // notificação do sistema; nunca abre Activity por cima das tarefas do usuário.
    private val incomingListener: () -> Unit = monitorAccessListener(monitorUiInvalidation)
    private val monitorStatusPoll = monitorStatusPoller { serviceRecovery.recoverAuthorizedServiceIfStopped(this) }
    internal val preparationShortcut = androidx.compose.runtime.mutableStateOf<PreparationShortcut?>(null)
    internal val controllerHeaderState = androidx.compose.runtime.mutableStateOf(ControllerHeaderState())
    internal val currentDeviceName: String get() = controllerHeaderState.value.title
    private var systemBackCallback: android.window.OnBackInvokedCallback? = null
    private data class OptionItem(val title: String, val subtitle: String = "", val action: () -> Unit)
    private val connectionHealthPoller = makeConnectionHealthPoller()
    private val poller = makeControllerPoller()
    override fun onCreate(savedInstanceState: Bundle?) {
        CrashJournal.stage = CrashJournal.Stage.CREATE
        recoveryRedirected = CrashJournal.needsRecovery(this)
        if (recoveryRedirected) { super.onCreate(null); openCrashRecovery(); return }
        setTheme(if (darkTheme()) android.R.style.Theme_Material_NoActionBar else android.R.style.Theme_Material_Light_NoActionBar)
        super.onCreate(savedInstanceState)
        RecentDevices.migrateLegacy(this)
        alsistemas.uaicelular.service.RemoteHealthScheduler.refresh(this)
        ConnectionHealthScheduler.refresh(this)
        alsistemas.uaicelular.updates.UpdateController.initialize(this)
        val firstPermissionWelcome = savedInstanceState == null && PermissionCenter.needsWelcome(this)
        mode = if (intent.getBooleanExtra(EXTRA_OPEN_BATTERY, false)) 5
            else if (intent.getBooleanExtra(EXTRA_OPEN_MONITOR, false)) 0
            else if (intent.getBooleanExtra(EXTRA_OPEN_MESSAGES, false) && noticeMatchesSelectedPair(intent)) 4
            else savedInstanceState?.getInt("active_mode", 5)?.takeIf { it in setOf(0, 1, 3, 4, 5) } ?: 5
        settingsSection = savedInstanceState?.getString("settings_section", "home") ?: "home"
        restoreSettingsHubState(savedInstanceState)
        permissionCenterQueue.addAll(savedInstanceState?.getStringArrayList("pending_permission_groups")
            ?.map { it.split('|') } ?: emptyList())
        if (intent.getBooleanExtra("open_connection_diagnostics", false)) {
            mode = 3
            settingsSection = "connection"
        }
        if (firstPermissionWelcome) {
            mode = 3
            settingsSection = "permissions"
        } else if (intent.getBooleanExtra(EXTRA_OPEN_UPDATES, false)) {
            mode = 3
            settingsSection = "updates"
        }
        batteryRemote = savedInstanceState?.getBoolean("battery_remote", false) ?: false
        batterySection = savedInstanceState?.getString("battery_section", "resumo") ?: "resumo"
        batteryHistoryType = savedInstanceState?.getString("battery_history_type", "ALL") ?: "ALL"
        batteryHistoryPeriod = savedInstanceState?.getString("battery_history_period", "ALL") ?: "ALL"
        messagesTab = savedInstanceState?.getInt("messages_tab", 0)?.coerceIn(0, 3) ?: 0
        if (mode == 4) {
            messagesHost = SettingsStore.getRemoteHost(this)
            messagesPairingScope = currentMessageScope(messagesHost)
            messagesBaselineMs = lastMessageViewedMs[messagesPairingScope] ?: 0L
        }
        settingsReturnMode = SettingsNavigationPolicy.returnMode(savedInstanceState?.getInt("settings_return_mode", 5) ?: 5)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        configureSystemBars()
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
        }
        val scroll = ScrollView(this).apply {
            setBackgroundColor(bg)
            isFillViewport = false
            clipToPadding = false
        }
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(12), dp(14), dp(19))
        }
        scroll.addView(content)
        permissionsNoticeHost = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(energyCompose { ForegroundUpdateBanner(foregroundUpdates.state.value,
            onDetails = { enterSettings("updates") }, onInstall = { confirmLocalUpdateInstall() }) })
        crashNoticeHost = createCrashNoticeHost(root)
        permissionsHeadingHost = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(permissionsHeadingHost, LinearLayout.LayoutParams(-1, -2))
        root.addView(withFloatingFunctionSearch(scroll), LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(permissionsNoticeHost, LinearLayout.LayoutParams(-1, -2))
        bottomNavigation = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        bottomNavigation.minimumHeight = dp(70)
        root.addView(bottomNavigation, LinearLayout.LayoutParams(-1, -2))
        installSafeInsets(root)
        setContentView(root)
        root.requestApplyInsets()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val callback = android.window.OnBackInvokedCallback {
                if (mode == 3) navigateBackFromSettings()
                else if (mode == 4) closeRemoteMessagesScreen()
                else if (mode == 5) finish() else navigateHome()
            }
            systemBackCallback = callback
            onBackInvokedDispatcher.registerOnBackInvokedCallback(
                android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT, callback
            )
        }
        render()
        if (firstPermissionWelcome) PermissionCenter.markWelcome(this)
        skipCoreNotice = CrashJournal.consumeSkipAutomaticNews()
        initializeInstitutionalCore()
    }
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (recoveryRedirected) return
        setIntent(intent)
        when {
            intent.getBooleanExtra(EXTRA_OPEN_BATTERY, false) -> {
                mode = 5
                batteryRemote = false
                render()
            }
            intent.getBooleanExtra(EXTRA_OPEN_MONITOR, false) -> navigateMainTab(0)
            intent.getBooleanExtra(EXTRA_OPEN_CALLS, false) -> consumeCallNotice(intent)
            intent.getBooleanExtra(EXTRA_OPEN_MESSAGES, false) -> {
                if (!noticeMatchesSelectedPair(intent)) {
                    message("Este aviso é de outro pareamento.")
                    return
                }
                // Uma notificação pode chegar quando a Activity ainda guarda mensagens de
                // outro aparelho. Reiniciar a central sempre elimina o texto antigo da RAM.
                openRemoteMessagesScreen()
            }
            intent.getBooleanExtra(EXTRA_OPEN_UPDATES, false) -> {
                enterSettings("updates")
            }
        }
    }
    override fun onDestroy() {
        if (recoveryRedirected) { super.onDestroy(); return }
        visibleBatteryHistory.close()
        activeUiDialog?.dismiss()
        activeUiDialog = null
        handler.removeCallbacks(monitorUiInvalidation)
        handler.removeCallbacks(monitorStatusPoll)
        handler.removeCallbacks(poller)
        handler.removeCallbacks(connectionHealthPoller)
        handler.removeCallbacks(batteryPoller)
        handler.removeCallbacks(remoteUpdateStatusPoller)
        foregroundUpdates.stop()
        batteryRequestGeneration++
        if (mode == 4) clearRemoteMessagesScreen()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            systemBackCallback?.let { onBackInvokedDispatcher.unregisterOnBackInvokedCallback(it) }
            systemBackCallback = null
        }
        super.onDestroy()
    }
    override fun onSaveInstanceState(outState: Bundle) {
        if (recoveryRedirected) { super.onSaveInstanceState(outState); return }
        outState.putInt("active_mode", mode)
        outState.putBoolean("battery_remote", batteryRemote)
        outState.putString("battery_section", batterySection)
        outState.putString("battery_history_type", batteryHistoryType)
        outState.putString("battery_history_period", batteryHistoryPeriod)
        outState.putInt("messages_tab", messagesTab)
        outState.putString("settings_section", settingsSection)
        saveSettingsHubState(outState)
        outState.putStringArrayList("pending_permission_groups", ArrayList(permissionCenterQueue.map { it.joinToString("|") }))
        outState.putInt("settings_return_mode", settingsReturnMode)
        super.onSaveInstanceState(outState)
    }
    override fun onResume() {
        if (recoveryRedirected) { super.onResume(); return }
        CrashJournal.stage = CrashJournal.Stage.RESUME
        alsistemas.uaicelular.core.VisibleMonitorUi.changed(true)
        super.onResume()
        active = true
        visibleBatteryHistory.start()
        alsistemas.uaicelular.updates.UpdateController.checkOnForeground(this)
        foregroundUpdates.start()
        AuthenticatedAccess.subscribe(incomingListener)
        watchAutoPairing()
        if (firstResume) firstResume = false else render() // onCreate já montou a primeira tela.
        refreshPermissionsNotice()
        serviceRecovery.recoverAuthorizedServiceIfStopped(this)
        if (mode == 4) loadRemoteMessages()
        ControllerNoticeFeed.subscribe(controllerNoticeListener)
        resumeRemoteNoticeActions()
        eventWatcher.start()
        handler.removeCallbacks(monitorStatusPoll)
        if (mode == 0) handler.postDelayed(monitorStatusPoll, 5_000L)
        handler.removeCallbacks(poller)
        handler.postDelayed(poller, 15_000L)
        handler.removeCallbacks(connectionHealthPoller)
        handler.postDelayed(connectionHealthPoller, 30_000L)
        handler.removeCallbacks(batteryPoller)
        if (mode == 5) handler.postDelayed(batteryPoller, 30_000L)
        handler.removeCallbacks(remoteUpdateStatusPoller)
        if (mode == 3 && settingsSection == "updates" &&
            android.os.SystemClock.elapsedRealtime() < updatePollingUntilMs)
            handler.postDelayed(remoteUpdateStatusPoller, 15_000L)
        CrashJournal.stage = CrashJournal.Stage.RUNNING
        crashNoticeHost?.let { host -> host.removeAllViews(); attachCrashNotice(host) }
        if (!skipCoreNotice) handler.post { showVersionNewsIfNeeded() }
    }
    override fun onPause() {
        if (recoveryRedirected) { super.onPause(); return }
        ControllerNoticeFeed.unsubscribe(controllerNoticeListener)
        remoteCallsDialog?.dismiss()
        eventWatcher.stop()
        alsistemas.uaicelular.transport.AutoPairing.listener = null
        alsistemas.uaicelular.core.VisibleMonitorUi.changed(false)
        active = false
        visibleBatteryHistory.stop()
        if (mode == 4) {
            messagesRequestGeneration++
            messagesLoading = false
        }
        AuthenticatedAccess.unsubscribe(incomingListener)
        handler.removeCallbacks(monitorStatusPoll)
        handler.removeCallbacks(poller)
        handler.removeCallbacks(connectionHealthPoller)
        handler.removeCallbacks(batteryPoller)
        handler.removeCallbacks(remoteUpdateStatusPoller)
        foregroundUpdates.stop()
        batteryRequestGeneration++
        handler.removeCallbacks(monitorUiInvalidation)
        // Uma resposta anterior não significa que ainda haja conexão ao voltar ao app.
        if ((mode == 1 || mode == 4) && remoteConnection.state == "connected") {
            remoteConnection.pause()
            updateConnectionLabels()
        }
        super.onPause()
    }
    internal fun render() {
        // Não manter Views do controlador na memória quando o usuário mudar de aba.
        if (mode != 1) remoteActionsUiCache = null
        energyOverviewState = null
        energyOverviewKey = null
        content.removeAllViews()
        renderPermissionPageChrome()
        if (mode != 0) displayedMonitorState = null
        if (mode == 4) { renderBottomNavigation(); refreshPermissionsNotice(); renderRemoteMessagesPage(); return }
        handler.removeCallbacks(monitorStatusPoll)
        if (active && mode == 0) handler.postDelayed(monitorStatusPoll, 5_000L)
        renderBottomNavigation()
        refreshPermissionsNotice()
        if (mode != 5 && mode != 3) renderMobileHeader()
        when (mode) {
            0 -> renderMonitor()
            5 -> renderBatteryScreen()
            3 -> renderSettingsModule()
            1 -> {
                renderController()
                content.post { if (active && mode == 1) refreshRemote(silent = true) }
            }
            else -> renderController()
        }
        if (mode == 3) {
            gap(17)
            addText("Somente em aparelhos próprios ou autorizados. Dados compartilhados exigem permissões locais.", 11f, muted = true)
        }
        if (mode == 0) displayedMonitorState = currentMonitorState()
    }
    /** Navegação principal: não toca em chaves, sockets ou permissões do Android. */
    internal fun navigateMainTab(destination: Int) {
        if (!SettingsNavigationPolicy.isMain(destination)) return
        if (mode == destination) return
        if (mode == 4) clearRemoteMessagesScreen()
        batteryRequestGeneration++
        handler.removeCallbacks(batteryPoller)
        if (destination == 5 && mode != 5) {
            batteryData = null
            batteryError = null
            batteryLoading = false
        }
        mode = destination
        settingsSection = "home"
        render()
        if (destination == 5 && active) handler.postDelayed(batteryPoller, 30_000L)
        if (destination == 5 && !skipCoreNotice) handler.post { showVersionNewsIfNeeded() }
        (content.parent as? ScrollView)?.scrollTo(0, 0)
    }
    /** Retorna à Energia, sem desconectar, perder chaves ou recriar o serviço. */
    private fun navigateHome() {
        navigateMainTab(5)
    }
    internal fun openSettingsModule() = enterSettings("home")
    private fun enterSettings(section: String) {
        if (mode != 3) {
            settingsHubState.value = SettingsHubState()
            settingsReturnMode = SettingsNavigationPolicy.returnMode(mode)
            if (mode == 4) clearRemoteMessagesScreen()
            if (mode == 5) {
                batteryRequestGeneration++
                batteryLoading = false
                handler.removeCallbacks(batteryPoller)
            }
        }
        mode = 3
        openSettingsSection(section)
    }
    internal fun openSettingsSection(section: String) {
        settingsSection = section
        handler.removeCallbacks(remoteUpdateStatusPoller)
        if (section == "updates" && active &&
            android.os.SystemClock.elapsedRealtime() < updatePollingUntilMs)
            handler.postDelayed(remoteUpdateStatusPoller, 15_000L)
        render()
        (content.parent as? ScrollView)?.scrollTo(0, 0)
    }
    internal fun closeSettingsModule() {
        if (mode != 3) return
        handler.removeCallbacks(remoteUpdateStatusPoller)
        mode = SettingsNavigationPolicy.returnMode(settingsReturnMode)
        settingsHubState.value = SettingsHubState()
        settingsSection = "home"
        render()
        handler.removeCallbacks(batteryPoller)
        if (mode == 5 && active) {
            if (batteryRemote) content.post {
                if (active && mode == 5 && batteryRemote && !batteryLoading) queryBatteryReport()
            }
            handler.postDelayed(batteryPoller, 30_000L)
            if (!skipCoreNotice) handler.post { showVersionNewsIfNeeded() }
        }
        (content.parent as? ScrollView)?.scrollTo(0, 0)
    }
    @Deprecated("Android Activity back callback")
    override fun onBackPressed() {
        if (mode == 3) navigateBackFromSettings()
        else if (mode == 4) closeRemoteMessagesScreen()
        else if (mode != 5) navigateHome() else super.onBackPressed()
    }
    /** Resposta centralizada: cada permissão mantém o fluxo específico e independente. */
    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<String>, grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        val granted = grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED
        when (requestCode) {
            PermissionCenter.REQUEST_CODE -> {
                // A concessão NÃO altera as opções locais de compartilhar SMS/áudio/posição.
                handler.post { requestNextPermissionCenterGroup() }
            }
            cameraPermissionRequest -> {
                if (granted) launchQrCapture()
                else message("Câmera não autorizada. Permita o acesso para ler o QR ou use IP/chave manual.")
            }
            notificationPermissionRequest -> {
                if (granted) startServiceExplicitly()
                else message("Autorize notificações para exibir o monitoramento ativo.")
            }
            9268 -> {
                message(if (granted) "Notificações de saúde autorizadas." else "Permissão de notificações negada; consulte alertas no painel.")
            }
            9275, 9276 -> onLocationPermissionsResult(requestCode, grantResults)
            smsReadPermissionRequest -> {
                SettingsStore.setShareSmsInbox(this, granted)
                message(if (granted) "Leitura de SMS ativada no monitorado. Mensagens de autenticação serão filtradas."
                    else "READ_SMS não autorizada. Alguns instaladores/versões do Android restringem essa permissão.")
            }
            smsSendPermissionRequest -> {
                SettingsStore.setAllowSmsReplies(this, granted)
                message(if (granted) "Respostas SMS habilitadas. Cada envio deverá ser solicitado no controlador."
                    else "SEND_SMS não autorizada no aparelho monitorado.")
            }
            smsReceivePermissionRequest -> {
                SettingsStore.setReceiveSmsEvents(this, granted)
                message(if (granted) "Recepção SMS habilitada no monitorado." else "RECEIVE_SMS não autorizada pelo Android.")
            }
            callLogPermissionRequest, liveNoticePermissionRequest -> onRemoteNoticePermission(requestCode, granted)
            audioPermissionRequest -> {
                SettingsStore.setCaptureInternalAudio(this, granted)
                message(if (granted) "Áudio interno habilitado. Inicie uma nova sessão de compartilhamento de tela."
                    else "RECORD_AUDIO não autorizado. O áudio interno continuará desligado.")
            }
            smsSimPermissionRequest -> {
                message(if (granted) "Seleção de chip disponível para SMS." else "READ_PHONE_STATE negada. Será usado o chip padrão.")
            }
            phoneNumberPermissionRequest -> {
                SettingsStore.setSharePhoneNumber(this, granted)
                message(if (granted) "Número da linha autorizado para consultas remotas autenticadas. Pode desativar em Permissões."
                    else "Número da linha não será compartilhado.")
            }
        }
    }
    @Deprecated("Compatibilidade com a Activity Android nativa")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 4321) return handleRecoveryPickerResult(resultCode, data)
        if (requestCode == 4293) return handleBatteryCsvResult(resultCode, data)
        if (requestCode == screenCaptureRequest) {
            if (resultCode == Activity.RESULT_OK && data != null &&
                SettingsStore.isMonitorEnabled(this) && MonitorService.isRunning) {
                try {
                    val serviceIntent = Intent(this, alsistemas.uaicelular.capture.ScreenShareService::class.java)
                        .setAction(alsistemas.uaicelular.capture.ScreenShareService.ACTION_START)
                        .putExtra(alsistemas.uaicelular.capture.ScreenShareService.EXTRA_RESULT_CODE, resultCode)
                        .putExtra(alsistemas.uaicelular.capture.ScreenShareService.EXTRA_RESULT_DATA, data)
                    if (Build.VERSION.SDK_INT >= 26) startForegroundService(serviceIntent)
                    else startService(serviceIntent)
                    message("Autorização recebida. Compartilhamento indicado na barra de notificações.")
                } catch (error: Exception) { message("Não foi possível iniciar a captura: ${error.message}") }
            } else message("Compartilhamento de tela não autorizado.")
            return
        }
        if (requestCode == qrScanRequest && resultCode == Activity.RESULT_OK) {
            val scanned = data?.getStringExtra(QrScanActivity.EXTRA_QR_RESULT) ?: return
            confirmQrCode(scanned)
        }
    }
    internal fun requestStart() {
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), notificationPermissionRequest)
        } else startServiceExplicitly()
    }
    internal fun startServiceExplicitly() {
        try {
            SecretVault.getOrCreateMonitorKey(this)
            SettingsStore.setMonitorEnabled(this, true)
            MonitorService.start(this)
            render()
        } catch (error: Exception) {
            SettingsStore.setMonitorEnabled(this, false)
            message("Não foi possível iniciar o serviço: ${error.message}")
        }
    }
    internal fun hasListener(): Boolean = try {
        val setting = Settings.Secure.getString(contentResolver, "enabled_notification_listeners").orEmpty()
        setting.split(':').any {
            ComponentName.unflattenFromString(it) == ComponentName(this, NotificationCaptureService::class.java)
        }
    } catch (_: Exception) { false }
    internal fun localIps(): String = try {
        NetworkInterface.getNetworkInterfaces().toList()
            .filter { it.isUp && !it.isLoopback }
            .flatMap { iface -> iface.inetAddresses.toList().filterIsInstance<Inet4Address>()
                .map { "${iface.name}: ${it.hostAddress}" } }
            .joinToString(" · ")
    } catch (_: Exception) { "" }
    internal fun formatDate(timestamp: Long): String = SimpleDateFormat("dd/MM HH:mm:ss", Locale.getDefault()).format(Date(timestamp))
    internal fun message(message: String) {
        if (mode == 3) render()
        showAppNotice("Uai Celular", message)
    }
}
