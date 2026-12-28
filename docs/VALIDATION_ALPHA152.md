# Validação alpha.152

- Escopo exclusivamente visual: paleta, cabeçalhos e adaptação de cartões e botões.
- Executar `python tools/check_distribution.py` e testes de `ToolLayoutPolicy`.
- Pendente: build Android, testes visuais nos três temas, diferentes larguras e escala de fonte, incluindo os diálogos e telas especializadas.

- Resultado local: 135 grupos estruturais aprovados. Três métodos Kotlin (9 asserções) executados com harness local de asserções, sem Gradle/JUnit. Core, serviços, segurança, transporte (exceto AppVersion), manifesto, ADB core e workflow idênticos à alpha.151 por comparação de bytes.
- O teste de regressão alpha.46 foi atualizado para exigir o getter de cor semântica, mantendo as verificações de receptor explícito da Activity.
- Dependências mantidas nesta etapa visual; não foi executado build Android completo.
