# Alpha.201 — Validação da tela de permissões

Escopo: somente apresentação de permissões do Android. Não modifica manifesto, solicitações, confirmação SMS, rotas de acesso, compartilhamento, assinatura ou armazenamento. SDK 36.

## Verificação local

- `python3 tools/check_distribution.py` — invariantes de distribuição e regressões estáticas, incluindo apresentação da alpha.201.
- Comparar com alpha.200: código de catálogo e autorização, manifesto, serviços e workflow devem permanecer iguais; AppVersion.NAME muda, WIRE_COMPAT permanece.
- Gradle/SDK e aparelho indisponíveis neste ambiente: build e validação visual pendentes.

## Verificação em aparelho próprio

1. Abrir Ajustes → Permissões; observar resumo numérico coerente com estados reais, inclusive localização aproximada, automática, indisponível e por sessão.
2. Em largura normal, verificar dois botões na mesma linha e quatro categorias. Em tela estreita/fonte grande, verificar reorganização sem corte, rolagem e alvos de toque.
3. Alternar categorias e conferir todos os textos; nenhuma seleção concede ou solicita permissões por si só. A abertura inicial seleciona a primeira categoria com pendências, ou Comuns se nenhuma.
4. Se não houver pendências comuns/SMS, verificar botões correspondentes inativos. Se houver, ações continuam explícitas, com a confirmação SMS original. Cancelar sem mudanças.
5. Rolar e usar a pesquisa no cabeçalho fixo. Voltar aos Ajustes e verificar que a lupa flutuante e o aviso superior original retornam quando aplicável.
6. Conferir temas claro, escuro, AMOLED e sistema. Testar TalkBack e fontes ampliadas. Confirmar que texto de privacidade e avisos específicos das categorias continuam presentes.
7. Concluir e retornar à seção anterior. Verificar atualização de estado após retorno do Android.
8. Executar CI: `gradle :app:testDebugUnitTest :app:assembleDebug`; instalar atualização assinada sobre versão anterior e confirmar preservação de dados.

Limites: os estados são instantâneos na renderização; a Activity reconstrói a tela após retorno do Android, podendo voltar à categoria inicial. Não há resultado de teste visual ou build local.
