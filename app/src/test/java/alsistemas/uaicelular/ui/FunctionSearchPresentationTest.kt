package alsistemas.uaicelular.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class FunctionSearchPresentationTest {
    @Test fun summaryReflectsQueryAndCount() {
        assertEquals("Todas as funções · 150 atalhos", functionSearchSummary("", 150))
        assertEquals("0 resultados", functionSearchSummary("teste", 0))
        assertEquals("1 função encontrada", functionSearchSummary("teste", 1))
        assertEquals("2 funções encontradas", functionSearchSummary("teste", 2))
    }

    @Test fun pathAvoidsDuplicateArea() {
        val item = AppFunction("sample", FunctionArea.SETTINGS, "Tema", "Ajustes", "",
            FunctionDestination.Settings("appearance"))
        assertEquals("Ajustes", functionSearchPath(item))
        assertEquals("Ajustes › Aparência", functionSearchPath(item.copy(path = "Aparência")))
    }
}
