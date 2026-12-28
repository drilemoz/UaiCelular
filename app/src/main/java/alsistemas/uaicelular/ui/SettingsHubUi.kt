package alsistemas.uaicelular.ui

import android.content.Intent
import alsistemas.uaicelular.R

internal data class SettingsDestination(
    val icon: Int, val title: String, val hint: String, val section: String,
)
internal data class SettingsGroup(val title: String, val entries: List<SettingsDestination>)

internal val settingGroups = listOf(
    SettingsGroup("SEGURANÇA E PERMISSÕES", listOf(
        SettingsDestination(R.drawable.ic_shield, "Preparar aparelho monitorado", "Autorizações, atualização e prontidão dos comandos", "preparation"),
        SettingsDestination(R.drawable.ic_shield, "Central de permissões", "Solicite todos os acessos e confira pendências", "permissions"),
        SettingsDestination(R.drawable.ic_shield, "Segurança e pareamento", "Chaves, dispositivos e revogação", "security"),
        SettingsDestination(R.drawable.ic_shield, "Bloqueio remoto", "Permissão e confirmação para bloquear", "lock"),
        SettingsDestination(R.drawable.ic_activity, "Diagnóstico", "Falhas, travamentos, servidor e permissões", "diagnostics"),
        SettingsDestination(R.drawable.ic_activity, "Estabilidade da conexão", "Latência, quedas, reconexão e histórico", "connection"),
        SettingsDestination(R.drawable.ic_shield, "Modo avançado ADB", "Conexão ADB local e autorizada", "adb"),
    )),
    SettingsGroup("RECUPERAÇÃO E LOCALIZAÇÃO", listOf(
        SettingsDestination(R.drawable.ic_pin, "Localização", "Recuperação automática e GPS", "location"),
        SettingsDestination(R.drawable.ic_power, "Serviço e recuperação", "Inicialização, retomada e parada", "service"),
        SettingsDestination(R.drawable.ic_wifi, "Conexão estável e WakeLock", "Doze, rede, CPU e economia de energia", "power"),
        SettingsDestination(R.drawable.ic_flashlight, "Som e lanterna", "Autorizações para localizar aparelho", "physical"),
    )),
    SettingsGroup("CÂMERA E TELA", listOf(
        SettingsDestination(R.drawable.ic_remote_camera, "Câmera e fotografia", "Permissão da câmera e sessão autorizada", "physical"),
        SettingsDestination(R.drawable.ic_monitor, "Tela e controle remoto", "Compartilhamento, toque e áudio", "screen"),
    )),
    SettingsGroup("ARQUIVOS E APLICATIVOS", listOf(
        SettingsDestination(R.drawable.ic_folder_download, "Arquivos e armazenamento", "Pasta fixa em Downloads", "files"),
        SettingsDestination(R.drawable.ic_phone, "Aplicativos instalados", "Compartilhamento da lista e abertura", "apps"),
    )),
    SettingsGroup("ALERTAS E COMUNICAÇÃO", listOf(
        SettingsDestination(R.drawable.ic_bell, "Notificações", "Acesso, seleção e respostas", "notifications"),
        SettingsDestination(R.drawable.ic_message, "SMS e telefonia", "Consulta, envio e chips", "sms"),
        SettingsDestination(R.drawable.ic_battery, "Bateria local contínua", "Coleta com tela apagada sem servidor remoto", "battery_local"),
        SettingsDestination(R.drawable.ic_wifi, "Bateria remota contínua", "Consulta autenticada opcional com economia e reconexão", "battery_remote"),
        SettingsDestination(R.drawable.ic_thermometer, "Alertas e proteção", "Bateria, temperatura e saúde", "health"),
    )),
    SettingsGroup("APARÊNCIA E APLICATIVO", listOf(
        SettingsDestination(R.drawable.ic_folder_download, "Atualizações", "GitHub Releases, download automático e instalação local", "updates"),
        SettingsDestination(R.drawable.ic_palette, "Aparência", "Temas claro, escuro, AMOLED e sistema", "appearance"),
        SettingsDestination(R.drawable.ic_info, "Novidades da versão", "Mudanças nesta atualização", "news"),
        SettingsDestination(R.drawable.ic_info, "Sobre", "Versão e privacidade", "about"),
    )),
)

/** Índice Compose: a seleção apenas navega; os controles e autorizações permanecem nas páginas existentes. */
internal fun MainActivity.renderSettingsHome() {
    val pending = PermissionCenter.pending(this).size
    content.addView(energyCompose {
        SettingsHomeContent(pending, settingGroups, settingsHubState.value,
            onState = { settingsHubState.value = it },
            onPermissions = { openSettingsSection("permissions") },
            onExit = { navigateBackFromSettings() },
            onOpen = { item ->
                if (item.section == "adb") startActivity(Intent(this, AdbActivity::class.java))
                else openSettingsSection(item.section)
            })
    })
}

internal fun MainActivity.restoreSettingsHubState(saved: android.os.Bundle?) {
    if (mode == 3) settingsHubState.value = SettingsHubState(
        saved?.getString("settings_hub_query").orEmpty(),
        saved?.getString("settings_hub_category")?.takeIf { key -> settingGroups.any { it.title == key } }
    )
}

internal fun MainActivity.saveSettingsHubState(out: android.os.Bundle) {
    if (mode == 3) {
        out.putString("settings_hub_query", settingsHubState.value.query)
        out.putString("settings_hub_category", settingsHubState.value.category)
    }
}

internal fun MainActivity.navigateBackFromSettings() {
    if (settingsSection != "home") {
        openSettingsSection("home")
    } else {
        val previous = settingsHubState.value.back()
        if (previous != null) settingsHubState.value = previous
        else closeSettingsModule()
    }
}
