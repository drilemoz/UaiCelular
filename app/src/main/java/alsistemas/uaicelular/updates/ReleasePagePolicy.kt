package alsistemas.uaicelular.updates

/** Limites separados para lista de releases e manifesto. Reduz a página sem pular posições. */
internal class ReleaseResponseTooLarge : IllegalArgumentException("Resposta GitHub muito grande")

internal class ReleasePagePolicy {
    companion object {
        const val WINDOW = 30
        const val MAX_LIST_BYTES = 4 * 1024 * 1024
        const val MAX_MANIFEST_BYTES = 1024 * 1024
    }
    // Os tamanhos são divisores sucessivos: o offset já lido sempre é alinhado.
    private val sizes = listOf(30, 10, 5, 1)
    private var preferred = 0

    fun <T> scan(fetch: (page: Int, size: Int) -> List<T>, visit: (List<T>) -> Unit) {
        var offset = 0
        var index = preferred
        while (offset < WINDOW) {
            val size = sizes[index]
            val items = try {
                fetch(offset / size + 1, size)
            } catch (e: ReleaseResponseTooLarge) {
                if (index == sizes.lastIndex) throw e
                index++
                preferred = index
                continue
            }
            require(items.size <= size) { "Paginação GitHub inválida" }
            visit(items.take(WINDOW - offset))
            if (items.size < size) return
            offset += items.size
        }
    }
}
