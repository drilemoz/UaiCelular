# Validação alpha.162

- `python tools/check_distribution.py`: validações estruturais, incluindo três destinos, engrenagem, retorno e preservação de polling.
- Política de retorno pura: 16 asserções locais em Kotlin, cobrindo os três destinos principais e cinco destinos inválidos/secundários em cada operação. Testes JUnit incluídos para CI.
- SDK 36, dependências, assinatura, permissões, serviços e protocolo preservados. A busca global e os atalhos contextuais para páginas de Ajustes continuam disponíveis.
- Compilação Android e testes no aparelho pendentes: abrir a engrenagem a partir das três telas; navegar por categorias; voltar pelo botão e sistema; retornar após trocar tema/recriar Activity; verificar retomada de atualização local/remota e acesso a partir de notificação de atualização; concluir a central de permissões.
