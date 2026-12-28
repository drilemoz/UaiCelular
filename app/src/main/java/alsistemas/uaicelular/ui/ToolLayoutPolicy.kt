package alsistemas.uaicelular.ui

/** Presentation only: decides when two-column information must stack. */
internal object ToolLayoutPolicy {
    fun stack(widthDp: Int, fontScale: Float): Boolean = widthDp < 360 || fontScale > 1.25f
    fun showHeaderSymbol(widthDp: Int, fontScale: Float): Boolean = !stack(widthDp, fontScale)
}
