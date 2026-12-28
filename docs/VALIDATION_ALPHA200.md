# Validação alpha.200 — revisão final do redesign

## Verificações estáticas
- Executar `python3 tools/check_distribution.py` na raiz do projeto.
- Confirmar versionName 0.1.0-alpha.200, versionCode 200, compileSdk e targetSdk 36, assinatura e workflow originais.
- Conferir superfícies Material 3 distintas do fundo e contraste de textos nos cartões de Ajustes.
- Conferir o botão de limpar busca de 48 dp e o rótulo acessível; limpeza do histórico volta à paginação inicial.

## Roteiro de teste físico (pendente)
1. Gerar o APK pela CI existente e conferir assinatura; instalar como atualização da versão anterior, sem desinstalar. Conferir que os dados locais foram mantidos. Fazer backup antes, se disponível.
2. Abrir Controlar, Monitorado e Energia; alternar entre abas, girar a tela e retornar após minimizar. Verificar que Ajustes abre pela engrenagem e que voltar retorna à página esperada.
3. Na engrenagem, navegar pelas categorias, buscar por termo, limpar pelo X, abrir resultado e voltar. Repetir em Novidades; conferir a alpha.200 e o histórico alpha.199.
4. Em Aparência, testar prévias e aplicar temas claro, escuro, AMOLED e sistema. Conferir cartões, textos, diálogos e navegação em fontes padrão e ampliadas; testar TalkBack.
5. Em Energia, observar corrente enquanto carrega (+), descarrega (−) e sem fluxo; verificar gráficos e rótulos.
6. Em dispositivos próprios e autorizados, conferir que estados, avisos de acesso, cancelamentos e revogações existentes permanecem corretos; não conceder novas permissões apenas para completar este teste.
7. Conferir telas de gerenciadores e ferramentas já autorizadas, estados vazios, rolagem e textos longos; cancelar ações sem confirmar.
8. Executar testes JVM e lint na CI. Registrar versão Android, modelo, passos, comportamento esperado e observado, prints e logs de qualquer falha.

## Limitações
A revisão não substitui build Android, testes instrumentados, nem auditoria independente de segurança. O projeto permanece híbrido em telas específicas. Nenhum teste físico foi executado nesta entrega; dependências mantidas para isolar alterações de apresentação.
