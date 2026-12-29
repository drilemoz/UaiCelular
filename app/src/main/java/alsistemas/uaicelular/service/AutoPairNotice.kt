package alsistemas.uaicelular.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import alsistemas.uaicelular.R
import alsistemas.uaicelular.transport.AutoPairing
import alsistemas.uaicelular.ui.MainActivity

/** Avisa o monitorado com o app fora da tela. O aceite acontece só dentro do app. */
internal object AutoPairNotice {
    private const val CHANNEL = "uai_auto_pair"
    const val ID = 3344

    fun show(context: Context, request: AutoPairing.Request) {
        runCatching {
            val manager = context.getSystemService(NotificationManager::class.java) ?: return
            manager.createNotificationChannel(NotificationChannel(CHANNEL, "Pedidos de pareamento",
                NotificationManager.IMPORTANCE_HIGH))
            val open = PendingIntent.getActivity(context, ID,
                Intent(context, MainActivity::class.java).putExtra(MainActivity.EXTRA_OPEN_MONITOR, true)
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            manager.notify(ID, Notification.Builder(context, CHANNEL).setSmallIcon(R.drawable.ic_bell)
                .setContentTitle("Pedido de acesso de ${request.name}")
                .setContentText("Toque para aceitar ou recusar.").setContentIntent(open)
                .setTimeoutAfter(AutoPairing.DECISION_SECONDS * 1000).setAutoCancel(true).build())
        }
    }
}
