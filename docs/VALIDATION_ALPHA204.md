# Validação alpha.204

- Instalar por cima da alpha.203 com a mesma assinatura; preservar pareamentos e configurações.
- Em build de teste, provocar exceção Java/Kotlin não tratada; reabrir e conferir tela de recuperação e TXT em Downloads/Uai Celular (Android 10+).
- Tentar abrir normalmente; conferir aviso persistente na tela principal. Dispensar e reabrir: não mostrar o mesmo erro. Outra falha deve gerar novo aviso e arquivo.
- Atualizar a partir de versão com falha registrada: verificar aviso sem bloquear a abertura.
- Recriar Activity e abrir diagnóstico repetidamente: não duplicar exportação concluída. Simular armazenamento indisponível e conferir fallback Salvar TXT; Android 8/9 usa seletor nativo.
- Conferir conteúdo sem mensagens, dados pessoais, credenciais ou dados de pareamento; relatório não é transmitido. Limpeza dos registros internos não apaga cópias exportadas em Downloads.
- Conferir ícone em launchers com máscaras circulares/quadradas e cores temáticas. Atualizador alpha.203 e SDK 36 preservados.
- Compilação Gradle, instalação e testes no aparelho pendentes (ambiente local sem SDK/Gradle).

Resultados locais: `python tools/check_distribution.py` aprovado (inclusive regressões anteriores); 15 verificações Kotlin/JVM da política de recuperação, aviso, nome do arquivo e sanitização aprovadas. APIs Android não exercitadas no ambiente local.
