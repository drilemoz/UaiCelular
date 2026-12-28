# Validação alpha.151

- Escopo: interface de Bateria (Resumo, Testes, Histórico e relatórios), seletores, documentação e metadados.
- Preservar as rotinas de coleta, cálculo, transporte, histórico e CSV. Não modificar serviços ou permissões.
- Executar `python tools/check_distribution.py` e testes da política Kotlin.
- Pendente: compilação Android via CI, testes de layout no dispositivo (320–800 dp, fontes ampliadas, três temas), troca local/remoto, filtros, relatório e exportação CSV.

- Resultado local: 134 grupos de verificações estruturais aprovados; 10 métodos de teste Kotlin executados com harness de asserções compatível (sem JUnit/Gradle). Arquivos de core, serviços, CSV, manifesto e workflow conferidos por hash contra alpha.150.
