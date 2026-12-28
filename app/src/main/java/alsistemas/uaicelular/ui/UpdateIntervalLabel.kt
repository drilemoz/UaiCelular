package alsistemas.uaicelular.ui

internal object UpdateIntervalLabel {
    fun format(minutes: Int): String = if (minutes < 60 || minutes % 60 != 0) "$minutes minutos"
        else "${minutes / 60} hora${if (minutes == 60) "" else "s"}"
}
