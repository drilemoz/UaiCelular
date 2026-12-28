# Validação alpha.203

## Testes em aparelho (pendentes)

1. Instalar por cima da alpha.202 com a mesma assinatura; confirmar preservação dos dados, pareamentos e diagnóstico.
2. Publicar Release posterior com manifesto oficial e APK assinado; abrir o app e conferir banner sem abrir Ajustes. Aguardar nova publicação com a tela aberta e observar consulta periódica (120 s, sujeita à duração da rede e cooldown).
3. Em rede não tarifada, com bateria suficiente, observar fila, percentual e conclusão; minimizar/reabrir e conferir continuidade. Com Wi-Fi obrigatório e rede tarifada, confirmar fila ou espera; desligar a opção somente se desejado. Com economia de bateria e bateria baixa, confirmar espera.
4. Cancelar o download em Ajustes; confirmar que a mesma versão não reinicia automaticamente, mesmo após nova consulta. Baixar manualmente; verificar nova versão posterior elegível.
5. Após validar SHA-256, versão, pacote e certificado, tocar Instalar. Autorizar a origem se necessário e confirmar no instalador Android; nunca instalar em segundo plano. Verificar que o banner desaparece após atualizar.
6. Testar APK de assinatura/hash incorretos, rede indisponível e ausência de Release elegível. Não permitir instalação do arquivo rejeitado. Confirmar funcionamento em temas claro/escuro/AMOLED e fonte ampliada.
7. Verificar recuperação da alpha.202, navegação e comandos remotos sem regressão. Nenhuma Activity de instalação deve abrir por comando remoto.

## Validação local

`python tools/check_distribution.py` e testes JVM da política. Compilação Gradle/SDK e ensaios físicos necessários.
