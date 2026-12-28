# Validação alpha.209 — AL Sistemas Core

Executado neste ambiente:
- `python tools/check_distribution.py`: 192 grupos de verificações estáticas. As verificações históricas sobre a antiga tela Sobre e diálogo de novidades foram atualizadas para os novos componentes; o limite de tamanho da MainActivity passou de 578 para 585 linhas (581 atuais), mantendo a implementação de UI em módulo separado.
- Kotlin/JVM: 15 cenários de regras puras em executor direto; adicionalmente, todos os 12 métodos de `CorePolicyTest` foram executados com um executor JVM e shim de asserções JUnit (não Gradle/JUnit Android). Casos: boas-vindas, reabertura, atualização, repetição, opção desativada, HTTPS, periodicidade, validade e Pix (fixture sintética não destinada a pagamento, chave incorreta, CRC alterado e dados inválidos). Não foi gerado QR de pagamento real.
- JSON Schema Draft 2020-12: schema e configuração local validados com `jsonschema` e verificador de formatos; três fixtures inválidas rejeitadas (versão de schema incompatível, configVersion zero, data inválida). Não equivale a executar o parser Android.
- ZIP: integridade e presença dos módulos, documentação, configuração, workflow e arquivos originais conferidas.

Pendências (não executadas):
- Build Gradle/Android, APK e instalação real: ambiente sem SDK Android e Gradle. Workflow existente deve executar `:app:testDebugUnitTest`, `:app:assembleDebug` e, com secrets, APK release/AAB.
- Testar em aparelho: primeira abertura após permissões; reabrir; atualização alpha.208 → alpha.209 com mesma assinatura; próxima atualização com notas armazenadas; recuperação; navegação/temas/escala de fonte; cópia/compartilhamento; sites/WhatsApp/e-mail; catálogo e mural vazios; testar aviso durante teste local, captura, diálogos; regressão das funcionalidades anteriores.
- API: endpoint ainda não configurado. Testar com servidor de homologação HTTPS: respostas válidas, inválidas, versões incompatíveis, falhas, cache, reinício, expiração, sincronização diária, links. Não foram executadas chamadas reais ao portal. Política pública de privacidade e dados reais de apoiadores/catálogo indisponíveis. Dados de pagamento remotos bloqueados; QR e Pix Copia e Cola só aparecem com código local fornecido pelo banco e validado.
