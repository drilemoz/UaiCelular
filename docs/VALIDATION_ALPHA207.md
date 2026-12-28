# Validação alpha.207

- Regressão reportada: alpha.205 mostra “Resposta GitHub muito grande” ao verificar atualização. A implementação anterior buscava 30 releases em uma única resposta limitada a 1 MiB.
- Limites: 4 MiB por página de releases, 1 MiB por manifesto. Ao ultrapassar o limite de lista, reduzir a página em 30/10/5/1 sem pular offsets; conservar menor tamanho durante o processo. A busca mantém a janela original de até 30 releases, não ignora versões alpha e não altera validação de manifesto, pacote, hash, certificado e confirmação local.
- Uma release individual acima de 4 MiB ainda causa erro explícito; erros HTTP/rede não provocam a redução. Restrições de API e conexão ainda se aplicam.
- Executar `python3 tools/check_distribution.py` e `gradle :app:testDebugUnitTest :app:assembleDebug` em ambiente Android SDK 36.
- Publicar APK assinado pela mesma chave do instalado; instalar manualmente alpha.207 sobre alpha.205/206 sem apagar dados. Verificar atualização online e simular uma release subsequente válida; verificar rejeição de APK incompatível ou sem assinatura correta. Confirmar download automático conforme preferências e instalação após consentimento local.
- Compilação Android, API real e teste no aparelho pendentes.
