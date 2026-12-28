# Validação alpha.205

- Execute `python3 tools/check_distribution.py` e o workflow Android existente.
- Abra o app normalmente após a atualização: Energia / Este aparelho / Resumo. Em instalação inicial, o fluxo de permissões existente continua prioritário; ao fechá-lo, voltar a Energia.
- Abra Controlar sem aparelho: estado “Não conectado”, botão Conectar no topo e nenhum cartão de leitura vazio. Os 12 atalhos continuam no painel e abrem o seletor se não houver pareamento.
- Em 320, 360 e 393 dp com escala normal, conferir quatro cartões em cada grupo, rótulos inteiros, sem arraste lateral; em escala maior, conferir duas ou uma coluna. Testar TalkBack e temas claro/escuro/AMOLED.
- Conectar aparelho autorizado: verificar estados intermediários, leitura autenticada, desconectar, menu de ações, e erro de conexão com cache corretamente identificado. Conferir que os mesmos consentimentos continuam necessários.
- Verificar voltar de Controlar/Monitorado para Energia e de Ajustes para a aba de origem; notificações e restauração após rotação preservadas.
- Build e execução em Android ainda precisam ser feitos no CI/aparelho.
