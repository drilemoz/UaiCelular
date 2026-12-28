package alsistemas.uaicelular.ui

import android.app.Activity
import android.content.Intent
import org.json.JSONObject

/** Exporta amostras disponíveis no relatório; histórico remoto é intencionalmente limitado. */
internal fun MainActivity.saveBatteryCsv(session: JSONObject) {
    val csv = buildString {
        appendLine("tipo;inicio_ms;instante_ms;percentual;modo;corrente_liquida_ma;fonte;temperatura_c;tensao_bateria_mv")
        val points = session.optJSONArray("points")
        if (points != null) for (index in 0 until points.length()) {
            val point = points.optJSONObject(index) ?: continue
            fun cell(key: String) = if (!point.has(key) || point.isNull(key)) "" else
                point.opt(key)?.toString()?.replace(';', ',')?.replace('\n', ' ') ?: ""
            appendLine(listOf(session.optString("kind"), session.optLong("startedAt").toString(),
                cell("wall"), cell("percent"), cell("mode"), cell("ma"), cell("source"),
                cell("temp"), cell("mv")).joinToString(";"))
        }
        appendLine("# Medidas: corrente líquida da bateria (Android), NÃO potência USB do painel")
        session.optJSONObject("lastSolarUsb")?.let { reading ->
            appendLine("# Última leitura MANUAL XL4015: ${reading.optDouble("panelVoltageV")} V IN, ${reading.optDouble("usbVoltageV")} V USB, ${reading.optDouble("usbCurrentA")} A, ${reading.optDouble("usbPowerW")} W")
        }
        if (!session.isNull("solarEstimatedUsbWh") && session.has("solarEstimatedUsbWh")) {
            appendLine("# Estimativa Wh com duração informada: ${session.optDouble("solarEstimatedUsbWh")}")
        }
        appendLine("# Exportação contém apenas amostras disponibilizadas no relatório consultado")
    }
    pendingBatteryCsv = csv
    try {
        startActivityForResult(Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "text/csv"
            putExtra(Intent.EXTRA_TITLE, "uai-celular-bateria-${session.optLong("startedAt")}.csv")
        }, 4293)
    } catch (error: Exception) {
        pendingBatteryCsv = null
        showAppNotice("Exportação indisponível", error.message ?: "Não foi possível abrir o seletor de arquivos.")
    }
}

internal fun MainActivity.handleBatteryCsvResult(resultCode: Int, data: Intent?) {
    val content = pendingBatteryCsv
    pendingBatteryCsv = null
    if (resultCode != Activity.RESULT_OK || content == null) return
    val uri = data?.data ?: return
    val result = runCatching { contentResolver.openOutputStream(uri, "w")?.use {
        it.write(content.toByteArray(Charsets.UTF_8))
    } ?: error("O destino não permitiu gravação.") }
    result.onSuccess { message("CSV de bateria salvo.") }
        .onFailure { showAppNotice("Falha na exportação", it.message ?: "Não foi possível salvar o CSV.") }
}
