# Validação alpha.149 — redesign etapa 2

Base alpha.148. Mudanças de apresentação apenas.

- `python3 tools/check_distribution.py`: aprovado, 132 mensagens PASSOU.
- Smoke test Kotlin de `AppearancePolicy`: 29 verificações aprovadas (larguras, escalas de fonte e empilhamento); não substitui testes Android.
- Conferir CI Android (compilação e testes JVM).
- Em aparelho real: abrir Controlar com e sem pareamento, conferir estados sem resposta/consulta recente, abrir opções, renomear e selecionar aparelho; testar desconexão e atualização.
- Alternar quatro destinos, voltar de Ajustes e Mensagens, abrir lupa, usar fonte ampliada e 320/360/393 dp; verificar claro/escuro/AMOLED, TalkBack e insets.
- Teste físico e compilação Android pendentes.
