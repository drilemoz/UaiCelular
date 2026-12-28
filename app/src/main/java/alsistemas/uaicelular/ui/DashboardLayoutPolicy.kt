package alsistemas.uaicelular.ui

/** Layout only: readable cards on narrow screens and with accessibility font scaling. */
internal object DashboardLayoutPolicy {
    fun columns(widthDp: Int, fontScale: Float): Int = when {
        widthDp < 360 || fontScale > 1.20f -> 1
        widthDp >= 600 -> 3
        else -> 2
    }
}
