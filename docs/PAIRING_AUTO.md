# Pareamento automático

1. O controlador procura a porta 37842 na sub-rede /24. O monitorado ativo responde com marca, modelo e versão, sem chave.
2. O controlador envia o compromisso SHA-256 da sua chave ECDH efêmera; depois as duas partes trocam chaves públicas.
3. Os dois mostram o mesmo código de 6 dígitos.
4. O monitorado aceita ou recusa (60 s). Só após o aceite a chave permanente é enviada, cifrada com AES-GCM.

Um pedido por vez; recusa ou expiração bloqueiam novos pedidos por 30 s.
Limites: o aparelho é visível na rede local enquanto o Monitorado estiver ativo; redes com isolamento de clientes ou fora de /24 podem não ser encontradas. O aceite exige conferir o código.
