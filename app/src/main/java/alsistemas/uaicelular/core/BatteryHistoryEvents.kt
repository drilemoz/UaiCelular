package alsistemas.uaicelular.core

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import java.util.concurrent.Executor

/** Observa somente a bateria local. O dono controla o ciclo de vida e a autorização de fundo. */
internal class BatteryHistoryEvents(
    private val context: Context,
    private val executor: Executor,
    private val allowed: () -> Boolean,
    private val onCollected: () -> Unit = {},
    private val onObserved: () -> Unit = {}
) {
    private val handler = Handler(Looper.getMainLooper())
    private var registered = false
    private var lastPower: Pair<Int, Int>? = null
    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (!registered) return
            val battery = if (intent.action == Intent.ACTION_BATTERY_CHANGED) intent else
                context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED)) ?: return
            val power = battery.getIntExtra(BatteryManager.EXTRA_PLUGGED, -1) to
                battery.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
            if (power == lastPower) return
            lastPower = power
            onObserved()
            collect(Intent(battery))
        }
    }
    private val pulse = object : Runnable {
        override fun run() {
            if (!registered) return
            collect(null)
            handler.postDelayed(this, 30_000L)
        }
    }
    private fun collect(battery: Intent?) {
        if (!allowed()) return
        executor.execute {
            if (allowed()) runCatching {
                BatterySessionStore.tick(context, battery)
            }.onSuccess { handler.post { if (registered) onCollected() } }
                .onFailure { Log.w("CelularBattery", "Histórico local indisponível", it) }
        }
    }
    fun start(periodic: Boolean = false) {
        if (registered) return
        lastPower = null
        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED).apply {
            addAction(Intent.ACTION_POWER_CONNECTED)
            addAction(Intent.ACTION_POWER_DISCONNECTED)
        }
        registered = true
        try {
            val sticky = if (Build.VERSION.SDK_INT >= 33)
                context.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
            else context.registerReceiver(receiver, filter)
            if (sticky != null) receiver.onReceive(context, sticky) else collect(null)
            if (periodic) handler.postDelayed(pulse, 30_000L)
        } catch (e: Exception) {
            stop()
            Log.w("CelularBattery", "Observação de bateria indisponível", e)
        }
    }
    fun stop() {
        handler.removeCallbacks(pulse)
        if (registered) runCatching { context.unregisterReceiver(receiver) }
        registered = false
        lastPower = null
    }
}
