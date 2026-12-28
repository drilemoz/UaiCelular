# Validação — 0.1.0-alpha.202

## Instalação e atualização (aparelho real)

1. Instalar alpha.201 assinada com a chave habitual; configurar tema, um pareamento autorizado e gerar amostras de energia. Fechar e instalar alpha.202 por cima (sem desinstalar). Repetir com uma instalação limpa separada.
2. Abrir, confirmar novidades, navegar pelas abas e voltar do segundo plano. Verificar ausência do diálogo de fechamento. Conferir dados, chaves, autorizações e tema preservados.
3. Ajustes > Diagnóstico > Diagnóstico de erros. Conferir versão, histórico e estados vazios; pesquisar por "travamento". No Android 11+, conferir encerramentos disponíveis da versão anterior (não há garantia de retenção do Android).
4. Abrir e fechar as novidades e demais janelas gerenciadas com Compose; verificar que não há exceção de ViewTreeLifecycleOwner e que os callbacks continuam funcionando.
5. Em uma compilação de teste local com depurador, provocar uma exceção Java/Kotlin não tratada na thread principal, depois em uma thread secundária. Não incluir um gatilho de falha na distribuição. Confirmar fechamento pelo Android, reabrir e verificar tela nativa, tipo e frames, sem mensagem de exceção. Copiar e compartilhar explicitamente; tentar abrir normalmente e confirmar que o mesmo relatório não bloqueia nova abertura e que o aviso automático de novidades é pulado somente nessa tentativa, sem marcar como lido. Provocar nova falha e confirmar novo desvio. Repetir até superar oito registros e conferir retenção.
6. Na tela normal de diagnóstico, testar cancelar e confirmar a limpeza dos registros locais; conferir que dados do aplicativo e histórico do sistema permanecem.
7. Verificar Android 8–10: a captura Java/Kotlin deve funcionar; histórico do sistema indica indisponibilidade. Em Android 11+, ANR, falhas nativas e falta de memória só aparecem se o sistema fornecer seus registros; não provocar em produção.

## Limites

Não há correção comprovada da causa original sem log e execução em dispositivo. O handler é best effort (falhas antes da Application, kill, ANR, falta de memória extrema e falhas nativas podem não passar por ele). A recuperação evita inicializar a interface normal, não reinicia automaticamente, não desativa serviços previamente autorizados e não altera dados ou permissões. Pode não ficar acessível se houver falha antes de MainActivity.onCreate. Não há coleta remota nem armazenamento de mensagens de exceção. Histórico do Android é limitado pelo próprio sistema e não informa versão. A tela nativa usa aparência independente das preferências do app. Testes de build/SDK e aparelho ainda pendentes no ambiente de entrega.
