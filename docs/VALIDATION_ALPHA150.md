# Validação alpha.150

- Executar `python tools/check_distribution.py` para conferir metadados, distribuição, 12 destinos únicos, consentimentos e políticas anteriores.
- Testes JVM de `DashboardLayoutPolicyTest`: larguras limítrofes e escalas de fonte. No dispositivo, revisar os três temas, rolagem, títulos e descrições, fontes ampliadas, atualização da telemetria, estado sem leitura e sem pareamento.
- Testar Monitorado ativo/inativo, ações locais, permissões pendentes, captura e acessos recentes em dois aparelhos próprios pareados. Confirmar que os diálogos de consentimento permanecem intactos.
- Compilação Android, testes instrumentados e verificação em dispositivo dependem de SDK/Gradle e CI. Validação estrutural não substitui build.

Resultado local: validador estrutural aprovado; os nove casos de layout foram executados com compilador Kotlin e JVM em harness independente (não a suíte Gradle/JUnit). Comparação com alpha.149 confirmou a função de despacho e os callbacks de ativação e consentimento de tela/câmera preservados. Build Android ainda pendente.
