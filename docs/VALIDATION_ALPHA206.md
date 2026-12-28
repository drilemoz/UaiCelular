# Validação alpha.206

- Executar `python3 tools/check_distribution.py` e workflow Android existente.
- Abertura normal: Energia / Resumo / Este aparelho; restauração de estado e rotas explícitas preservadas.
- Conferir quatro itens na mesma linha em largura útil >= 288 dp e fonte normal; fonte ampliada usa duas colunas (ou uma em janela muito estreita).
- Origem: tocar Local/Remoto, conferir estado selecionado e bloqueio de Remoto sem pareamento. Não mostrar aviso na leitura local.
- Histórico: testar todos os tipos e períodos, limpar filtros, comparar sessões e abrir relatórios existentes.
- Conferir estado vazio sem filtro e com filtro, pesquisa nas três abas e aviso de permissões com Revisar/Dispensar.
- Temas claro, escuro, AMOLED; fontes grandes e TalkBack. Conferir atualização e assinatura via CI.
- Não executados neste ambiente: build Android, teste físico.
