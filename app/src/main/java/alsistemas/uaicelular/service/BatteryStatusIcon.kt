package alsistemas.uaicelular.service

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.drawable.Icon

/** Número da bateria como ícone monocromático da barra de status. */
internal object BatteryStatusIcon {
    fun of(percent: Int): Icon {
        val size = 96
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create("sans-serif-condensed", Typeface.BOLD)
            textSize = 84f
        }
        val text = percent.coerceIn(0, 100).toString()
        val width = paint.measureText(text)
        if (width > size - 2) paint.textSize *= (size - 2) / width
        val metrics = paint.fontMetrics
        Canvas(bitmap).drawText(text, size / 2f, size / 2f - (metrics.ascent + metrics.descent) / 2f, paint)
        return Icon.createWithBitmap(bitmap)
    }
}
