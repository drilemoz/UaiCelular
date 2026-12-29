package alsistemas.uaicelular.ui

import org.json.JSONObject

/** Agrupa somente na apresentação: mesmo tipo, nível contínuo e pausa de até 2 h. */
internal object BatterySessionGrouping {
    private const val MAX_PAUSE_MS = 2 * 3_600_000L

    /** Entrada ordenada da mais nova para a mais antiga; o booleano marca sessão automática. */
    fun group(items: List<Pair<JSONObject, Boolean>>): List<List<Pair<JSONObject, Boolean>>> {
        val groups = mutableListOf<MutableList<Pair<JSONObject, Boolean>>>()
        var open: MutableList<Pair<JSONObject, Boolean>>? = null
        for (entry in items) {
            val (item, auto) = entry
            if (!auto) { groups.add(mutableListOf(entry)); continue }
            val current = open
            if (current != null && continues(item, current.last().first)) current.add(entry)
            else mutableListOf(entry).also { groups.add(it); open = it }
        }
        // Registros de 0 s sem variação, isolados e encerrados, não dizem nada na lista.
        return groups.filterNot { g ->
            if (g.size != 1) return@filterNot false
            val (item, auto) = g.first()
            auto && !item.optBoolean("active") && item.optLong("durationMs") <= 0L &&
                item.optInt("initialPercent") == item.optInt("finalPercent")
        }
    }

    private fun continues(older: JSONObject, newer: JSONObject): Boolean {
        val kind = newer.optString("kind")
        if (older.optString("kind") != kind) return false
        val end = older.optLong("endedAt", 0L)
        if (end <= 0L || newer.optLong("startedAt") - end !in 0L..MAX_PAUSE_MS) return false
        val before = older.optInt("finalPercent", -1)
        val after = newer.optInt("initialPercent", -1)
        if (before < 0 || after < 0) return false
        return if (kind == "CHARGE") after >= before - 1 else after <= before + 1
    }
}
