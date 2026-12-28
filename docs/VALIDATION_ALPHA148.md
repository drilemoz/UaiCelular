# Validação alpha.148 — redesign etapa 1

Base: ZIP Celular-Remoto-v0.1.0-alpha.147.zip fornecido pelo usuário.

## Escopo
- DesignTokens e paleta compartilhada entre MainActivity e MonitorScreenSkin; AMOLED real nas telas que usam essa skin.
- Formas, tipografia e feedback de toque nos componentes comuns, grades e diálogos. Sem mudanças de rotas ou listeners.
- Recursos XML de diálogos alinhados; preservados os controles e os textos de autorização.
- Versão 148, SDK 36, WIRE_COMPAT alpha.111 e workflow de APK preservado.

## Verificações
- `python3 tools/check_distribution.py`: invariantes estruturais anteriores e desta etapa aprovados.
- Kotlin/JVM puro: smoke test com 56 verificações de seleção de temas e contraste >= 4,5:1 para os papéis textuais testados. Casos correspondentes em `DesignTokensTest.kt` para CI.
- XML: parsing dos recursos alterados aprovado.
- Não executados: testes JUnit via Gradle, build Android, instalação e testes visuais em aparelho (SDK/Gradle indisponíveis neste ambiente).

## Próximos testes
- Abrir os quatro temas, alternar modo noturno do sistema, conferir legibilidade em 320/360/600 dp e fonte ampliada.
- Verificar toque, navegação, diálogos de confirmação e cancelamento, sem ampliar autorizações.
- Verificar renderização das telas especializadas e das áreas com estilos próprios, ainda não redesenhadas individualmente.
- Validar build e APK no workflow existente; testar atualização sobre alpha.147 e sessão autorizada entre dois aparelhos.
