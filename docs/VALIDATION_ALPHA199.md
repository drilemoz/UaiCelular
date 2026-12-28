# Validação alpha.199

- Comparar as paletas de Compose e Android Views em claro, escuro, AMOLED e sistema. Verificar diálogos, campos, navegação e telas híbridas; superfícies nativas usam níveis de contêiner para separar cartões do fundo.
- Verificar ações de confirmação em telas estreitas e fontes ampliadas: botões de pelo menos 48 dp, empilhamento quando necessário, cancelamento e confirmação distintos, contraste da ação destrutiva. Confirmar que nenhuma ação é disparada ao abrir ou cancelar.
- Verificar cabeçalhos e opções com descrições longas, rolagem e leitura por TalkBack. Cabeçalhos nativos anunciam seu papel a partir da API 28.
- As formas padrão dos dois hosts Compose usam os mesmos raios de cartões e controles nativos; componentes com formas explícitas continuam independentes.
- Executar build Android, testes JVM e testes em aparelho, inclusive Energia (+/−), engrenagem, diálogos, câmera e mapas em aparelhos próprios e autorizados. Não houve migração completa das telas nativas específicas nesta revisão.
