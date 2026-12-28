# Validação — alpha.211

- `tools/check_distribution.py`: 192 grupos aprovados.
- Nove métodos de `MonitorNotificationContentTest` executados na JVM com kotlinc e kotlin.test (adaptação temporária dos imports JUnit, sem mudar as asserções).
- Corrente positiva, negativa inclusive com fonte conectada, zero, ausência de leitura, sinal conflitante, leitura expirada, previsão e composição do corpo.
- A leitura usa corrente líquida selecionada por BatteryReader, que pode recorrer à média Android ou contador quando necessário. Sinal positivo em estado de descarga permanece indisponível por conflito; nenhum sinal é invertido.
- Compilação Android e validação visual da notificação recolhida/expandida pendentes. Android pode truncar linhas conforme tamanho da tela e fonte.
