package alsistemas.uaicelular.ui

/** Four shortcuts per group at normal phone widths; respect larger accessibility text. */
internal object ControllerGridPolicy {
    fun columns(widthDp: Float, fontScale: Float): Int = when {
        widthDp >= 288f && fontScale <= 1.2f -> 4
        widthDp >= 220f && fontScale <= 1.6f -> 2
        else -> 1
    }
}
