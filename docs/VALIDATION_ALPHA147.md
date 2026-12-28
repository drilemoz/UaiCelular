# Verificação da alpha.147

Base: ZIP fornecido pelo usuário, `0.1.0-alpha.146`.

## Alterações

- `BatteryLabMath`: aceita corrente negativa válida e mantém sinais separados somente para intervalos com duas leituras concordantes, usando tempo monotônico e fonte Android confiável.
- `BatteryLabStore`: compatibilidade com sessões antigas; resumo deixa métricas assinadas legadas indisponíveis em vez de inventar valores; leitura manual USB apenas no teste SOLAR local ativo. Não existe coleta do XL4015 pelo Android.
- `BatteryScreenUi`: diálogo de leitura solar, indicação de corrente líquida negativa, estimativa de energia por tempo informado, comparação de painéis e opção Salvar CSV.
- `BatteryCsvUi`: usa Storage Access Framework e `ACTION_CREATE_DOCUMENT`, sem permissões extras. CSV contém as amostras disponibilizadas no relatório (limitadas por desenho), não a sequência completa remotamente armazenada.
- Gradle/AppVersion/README/CHANGELOG/RELEASE_NOTES/AGENTS/ARCHITECTURE/VersionNewsUi alinhados com alpha.147. WIRE_COMPAT=alpha.111.

## Execução e pendências

- **Executado:** `python3 tools/check_distribution.py` — passou, incluindo invariantes de 147 e regressões até 146.
- **Executado:** `python3 -m py_compile tools/check_distribution.py` — passou.
- **Executado:** `kotlinc BatteryLabMath.kt SolarUsbMath.kt Smoke.kt -include-runtime ...` e `java -jar smoke.jar` — passaram 11 verificações Kotlin puro, incluindo corrente negativa, mudança de sinal, potência, Wh e dados inválidos.
- **Não executado:** testes JUnit/Gradle ou compilação Android completa, pois o ambiente não dispõe de Android SDK e Gradle. Os testes JUnit foram atualizados para CI.
- **Pendente**: compilação completa do aplicativo no GitHub Actions e validação em aparelho real (registro do painel, CSV via seletor, reinício da Activity durante seletor, ligação com aparelho remoto, serviço de monitoramento ativo, rota com sombra).
- Segredos e dados pessoais não foram adicionados. O app não pode medir diretamente o USB ou o painel pelo Android.
