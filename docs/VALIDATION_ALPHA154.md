# Validação alpha.154

Fonte: workflow Gerar APK e Release 42, etapa Testes e APK Debug, 29/11/2026. `compileDebugKotlin` falhou por `overrides nothing` e incompatibilidade de tipos no callback de permissões. A assinatura esperada pelo compilador é `Array<String>`.

Correção: somente a assinatura de MainActivity muda; chamada super e corpo do callback preservados. Outras Activities nativas não alteradas. Metadados e novidades atualizados.

Verificação local: `python3 tools/check_distribution.py`, comparação de arquivos e teste de integridade ZIP. O build Android, os testes JVM Gradle e o teste de permissões em aparelho dependem de nova execução.
