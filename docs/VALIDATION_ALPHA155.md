# Validação alpha.155

Migração incremental de testes ativos, cabeçalhos de relatórios, seleção de métrica e detalhes para Compose. Gráfico usa AndroidView com a View nativa existente; zero no eixo da corrente e limites de percentual corrigidos. Formulários nativos, CSV, compartilhamento, confirmação de finalização, XL4015 e regras de lacunas mantidos.

Executar `python3 tools/check_distribution.py` e testes `EnergyChartPolicyTest`. A compilação Android completa e os testes visuais (incluindo abertura/fechamento dos relatórios, alteração de métrica, tema, fonte ampliada e finalização) dependem de CI e aparelho.

Resultado local: 138 verificações estruturais aprovadas e 7 asserções executadas via kotlinc/JVM em EnergyChartPolicy e BatteryDashboardPolicy. Testes JUnit equivalentes adicionados; Gradle Android não executado neste ambiente.
