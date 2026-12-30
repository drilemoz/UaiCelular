# 0.1.0-alpha.228

- Localização redesenhada: mapa em tela quase inteira, botões flutuantes e painel de situação.
- Intervalo, atualização automática, mapa online, copiar e créditos foram para o menu.
- Guia de ativação quando o GPS do monitorado não está configurado; marcador cinza quando a posição não é ao vivo.
- O mapa online é perguntado na primeira abertura de cada aparelho.

Build Android e teste físico pendentes.

# 0.1.0-alpha.227

- Notificações: todos os apps passam a ser compartilhados por padrão, sem seleção (financeiros e códigos continuam filtrados).
- Um único interruptor no monitorado desliga o compartilhamento.
- A aba Notificações informa o que falta no outro celular.

Build Android e teste físico pendentes.

# 0.1.0-alpha.226

- Mensagens: info, atualização por eventos, avisos em tempo real e atualizar viraram ícones no topo.
- Quatro abas: SMS, Notificações, Chamadas e Detalhes (envios e MMS).
- Conversas mais compactas, com o card inteiro tocável e resposta por ícone.
- O aviso de acessos pendentes, depois de fechado, só volta após reinstalar ou limpar os dados.

Build Android e teste físico pendentes.

# 0.1.0-alpha.225

- Popups abrem como painel que sobe da parte de baixo.
- Teste de bateria: Cancelar e Iniciar ficam fixos; o teclado não abre sozinho.
- Listas de ajustes, histórico e Tela/Câmera/Foto com o mesmo estilo de cartão.

Build Android e teste físico pendentes.

# 0.1.0-alpha.224

- Notificação: a barra mostra o número da bateria enquanto a coleta ou o Monitorado estiver ativo.
- Resumo da Energia: blocos maiores em telas altas e ícones nos dados da sessão.
- Testes: cartões com ícones; céu e tela escolhidos por botões lado a lado.

Build Android e teste físico pendentes.

# 0.1.0-alpha.223

- Energia: a sessão em andamento aparece em cards no Resumo, com ícones de detalhes, gráficos e compartilhar.
- Previsão mostra o horário aproximado.
- Histórico: sessões seguidas aparecem agrupadas; os registros originais abrem ao tocar.
- Novidades e Releases mostram somente a versão atual.

Build Android e teste físico pendentes.

# 0.1.0-alpha.222

- Conectar aparelho: opção Automático procura na rede local; o monitorado aceita ou recusa, e os dois mostram o mesmo código.
- QR lido ou pedido automático leva o monitorado para a aba Monitorado.
- Controlar: removida a atividade recente de arquivos.
- Monitorado: estado ao lado de "Este aparelho"; avisos de privacidade no ícone de informação.
- Energia: cartões menores.

Build Android e teste em dois aparelhos pendentes.

# 0.1.0-alpha.221

- Ações locais lado a lado; Tela, Câmera e Foto lado a lado.
- Permissões e preparação passou para o ícone de escudo no topo da aba Monitorado.
- A seção Acessos autenticados saiu. Quando há acesso recente, o cartão de estado mostra o aparelho e abre IP, método e horários em um popup.

Build Android e teste físico pendentes.

# 0.1.0-alpha.220

- Atualizações automáticas: o app consultava `drilemoz/UaiRemoto`, mas as Releases saem de `drilemoz/UaiCelular`.
- A conferência do CI agora falha se o atualizador apontar para outro repositório.

Instalações anteriores precisam instalar este APK manualmente uma vez. Build Android e teste físico pendentes.

# 0.1.0-alpha.219

- Temperatura e Wi‑Fi ao lado da porcentagem da bateria, em um único cartão (empilhados com fonte grande ou tela estreita).
- Preparação do monitorado virou um ícone de escudo ao lado da pesquisa e dos ajustes, com ponto de aviso quando há itens a configurar.
- Painel de preparação redesenhado: barra de progresso, grupos por situação e pendências em destaque.
- Removida a linha repetida "Resposta autenticada"; o horário continua no cartão do aparelho.

Build Android e teste físico pendentes.

# 0.1.0-alpha.218

Correção da conferência de versão no GitHub Actions e documentação sincronizada. Build Android e teste físico pendentes.

# 0.1.0-alpha.217

Rótulo `Uai Celular` fixado no aplicativo e na tela de inicialização.

# 0.1.0-alpha.216

Correção de leitura de QR após a renomeação para Uai Celular: compatibilidade com esquemas anteriores, limpeza de caracteres de transporte e validação estrita preservada. Falhas de pareamento agora mostram o detalhe técnico. Build Android e teste físico pendentes.

# 0.1.0-alpha.215

Adicionado `app_identity.json` (nome e versão para o GitHub Manager), pasta raiz do ZIP `UaiCelular` e atualizador apontando para `drilemoz/UaiRemoto`. Build Android pendente.

# 0.1.0-alpha.214

Renomeação completa para Uai Celular: pacote `alsistemas.uaicelular`, pastas, textos, documentos, APK `UaiCelular`, manifesto de atualização e esquema de QR. Instalação independente; gere novo QR e use a mesma versão nos dois aparelhos. O repositório GitHub ainda não foi renomeado. Build Android pendente.

# 0.1.0-alpha.213

Workflow de APK com execução manual: GitHub Actions > Gerar APK e Release > Run workflow. O build automático em push na `main` continua. Build Android pendente.

# 0.1.0-alpha.212

Novo nome: Uai Celular. Novo pacote Android: `alsistemas.uaicelular`. Identidade visual textual, APK, manifesto de atualização e configuração institucional sincronizados. Instalação independente, sem migração de dados anteriores. SDK 36 e fluxo de distribuição preservados.

# 0.1.0-alpha.211

Notificação de bateria compacta: percentual, temperatura e corrente líquida na primeira linha, previsão na segunda e remoto na terceira. Build Android pendente.

# 0.1.0-alpha.210

AL Sistemas Core: informações institucionais, apoio voluntário, mural, catálogo e comunicados. Boas-vindas e novidades únicas, cache offline e preparação para API. Build Android pendente.

# 0.1.0-alpha.208

Histórico de carga e descarga local, testes compactos e aviso inferior. Coleta de fundo permanece opcional. Build Android pendente.

# 0.1.0-alpha.207

Corrige a consulta de releases grandes do GitHub com limites separados e paginação adaptativa. SDK 36; build e teste online pendentes.

# 0.1.0-alpha.206

Energia compacta: navegação em quatro itens, filtros por ícones, pesquisa no cabeçalho e aviso reduzido. SDK 36. Build e teste físico pendentes.

# Uai Celular v0.1.0-alpha.205 — Controlar compacto

- Conectar no topo, quatro atalhos por linha em telas usuais, sem indicadores vazios e abertura no resumo local de Energia. Build Android pendente.

# Uai Celular v0.1.0-alpha.204 — Recuperação e ícone

- Aviso após recuperação, TXT local em Downloads e novo ícone. Android 8/9: exportação pelo seletor. Build Android pendente.

# Uai Celular v0.1.0-alpha.203 — Atualizações visíveis

- Banner com versão, estado, progresso e instalação; consulta automática em uso a cada dois minutos. Cancelamento respeitado. Build Android pendente.

# Uai Celular v0.1.0-alpha.202 — Diagnóstico de erros

- Histórico local de falhas, recuperação nativa sem limpar dados, relatório compartilhável e histórico do Android 11+. Owners de diálogo corrigidos. Causa anterior não confirmada; build Android pendente.

# Uai Celular v0.1.0-alpha.201 — Permissões compactas

- Ações lado a lado quando couberem, filtros responsivos, estados legíveis e pesquisa no cabeçalho. Build Android pendente.

# Uai Celular v0.1.0-alpha.200 — Revisão final

- Cartões de Ajustes com superfícies distintas; busca compacta e acessível em Ajustes e Novidades.
- Cronograma de redesign encerrado no código; compilação e validação funcional ainda pendentes.

# Uai Celular v0.1.0-alpha.199 — Padronização e acabamento

- Paleta, formas padrão, diálogos e legibilidade de cabeçalhos e seletores alinhados; compilação Android pendente.

# Uai Celular v0.1.0-alpha.198 — Ferramentas internas

- Estado local, acesso recebido e campos de detalhes modernizados; build Android pendente.

# Uai Celular v0.1.0-alpha.197 — Gerenciadores em Material 3

- Lista e grade de arquivos, cartões de aplicativos, títulos e resumo da pasta modernizados. Build Android pendente.

# Uai Celular v0.1.0-alpha.196 — Acabamento de Ajustes

- Páginas da engrenagem padronizadas; cartões de estado, métricas e ações em Compose. Diálogos e seletores existentes mantidos. Build Android pendente.

# Uai Celular v0.1.0-alpha.195 — Ajustes em Compose

- Notificações, aplicativos, SMS e telefonia, bloqueio, tela e serviço/recuperação redesenhados. Build Android pendente.

# Uai Celular v0.1.0-alpha.194 — Gráficos de Energia

- Gráficos com eixos ampliados, altura adaptativa e referência zero tracejada. Build Android pendente.

# Uai Celular v0.1.0-alpha.193 — Tipografia compartilhada

- Hierarquia tipográfica unificada em Compose, com tamanhos escaláveis e indicador de Energia integrado. Build Android pendente.

# Uai Celular v0.1.0-alpha.192 — Paleta Material 3 unificada

- Tema compartilhado pelos componentes Compose, com papéis de cor explícitos e prévias sincronizadas. Build Android pendente.

# Uai Celular v0.1.0-alpha.191 — Avisos informativos em Compose

- Conteúdo compartilhado Material 3; confirmações de ações inalteradas. Build Android pendente.

# Uai Celular v0.1.0-alpha.190 — Acabamento das janelas de novidades

- Botões Compose de confirmação, histórico e fechamento. Build Android pendente.

# Uai Celular v0.1.0-alpha.189 — Intervalo de atualizações locais

- Seletor Material 3 com indicação da opção atual. Agendamento preservado. Build Android pendente.

# Uai Celular v0.1.0-alpha.188 — Pesquisa global em Compose

- Lista de resultados em Material 3, contagem acessível e estado vazio com limpeza. Campo nativo e catálogo preservados. Build Android pendente.

# Uai Celular v0.1.0-alpha.187 — Navegação principal em Compose

- Barra inferior Material 3 e cabeçalhos principais em Compose. Build Android pendente.

# Uai Celular v0.1.0-alpha.186 — Monitorado: acabamento visual

- Apresentação de compartilhamento e avisos em Compose. Build Android pendente.

# Uai Celular v0.1.0-alpha.185 — Monitorado: acessos autenticados

- Lista e detalhes em Compose; intervalo de acesso, ações e confirmações preservados. Build Android pendente.

# Uai Celular v0.1.0-alpha.184 — Monitorado: ações locais

- Botões locais em Compose; condições e callbacks existentes preservados. Build Android pendente.

# Uai Celular v0.1.0-alpha.183 — Monitorado: permissões e preparação

- Estados individuais das permissões locais e mesmos destinos de revisão; build Android pendente.

# Uai Celular v0.1.0-alpha.182 — Monitorado: estado local

- Novo painel de estado local em Compose, sem alterações nas autorizações ou serviços.

# Uai Celular v0.1.0-alpha.181 — Controlar: falhas de conexão

- Falhas em Compose e aviso preservado com cache; ações existentes mantidas. Build Android pendente.

# Uai Celular v0.1.0-alpha.180 — Controlar: cartões auxiliares

- Três cartões auxiliares em Compose, condições e ações preservadas. Build Android pendente.

# Uai Celular v0.1.0-alpha.179 — Controlar: ferramentas

- Grade Compose responsiva; mesmas 12 entradas e autorizações. Build Android pendente.

# Uai Celular v0.1.0-alpha.178 — Controlar: cabeçalho

- Cabeçalho em Compose; menu e ações preservados. Build Android pendente.

# Uai Celular v0.1.0-alpha.177 — Controlar: informações do aparelho

- Painel de telemetria em Compose; cabeçalho de conexão e ferramentas ainda híbridos. Build Android pendente.

# Uai Celular v0.1.0-alpha.176 — Busca agrupada nos Ajustes

- Busca agrupada com contagem por categoria; inventário das páginas híbridas. Build Android pendente.

# Uai Celular v0.1.0-alpha.175 — Acessibilidade dos Ajustes

- Índice, Aparência e Novidades com melhorias semânticas e de busca. Compilação e teste TalkBack pendentes.

# Uai Celular v0.1.0-alpha.174 — Detalhes de novidades

- Sobre e Novidades compartilham o novo detalhe de leitura. Histórico compacto e busca renovada. Build Android pendente.

# Uai Celular v0.1.0-alpha.173 — Navegação dos Ajustes

- Estado temporário da busca e categoria preservado; retorno em etapas. Build Android pendente.

# Uai Celular v0.1.0-alpha.172 — Aparência

- Prévia dos quatro temas com aplicação explícita e indicação do tema ativo. Compilação Android pendente.

# Uai Celular v0.1.0-alpha.171 — Arquivos e armazenamento

- Página informativa em Compose, com limites e privacidade destacados. Build Android pendente.

# Uai Celular v0.1.0-alpha.170 — Som e lanterna

- Apresentação das autorizações locais em Compose; compilação Android pendente.

# Uai Celular v0.1.0-alpha.169 — Segurança

- Página Segurança em Compose, com aviso e ação explícita de revogação. Build Android pendente.

# Uai Celular v0.1.0-alpha.168 — Bateria local contínua

- Estado, preferência e ações em Compose; retomada do polling pelo atalho de Energia. Build Android pendente.

# Uai Celular v0.1.0-alpha.167 — Alertas e proteção

- Preferências, diagnóstico de notificações e tentativas recentes em Compose. Build Android pendente.

# Uai Celular v0.1.0-alpha.166 — Estabilidade da conexão

- Resumo e histórico de sondagens em Compose; correção de sintaxe no histórico de novidades. Build Android pendente.

# Uai Celular v0.1.0-alpha.165 — Diagnóstico local

- Grupos de diagnóstico e resumo do servidor em Compose; confirmação de permissões preservada. Build Android pendente.

# Uai Celular v0.1.0-alpha.164 — Atualizações locais

- Nova apresentação do APK e opções automáticas locais. Build Android pendente.

# Uai Celular v0.1.0-alpha.163 — Sobre e Novidades

- Informações do aplicativo e histórico pesquisável em Compose.
- Modal de novidades com conteúdo Compose e janela nativa preservada; compilação Android pendente.

# Uai Celular v0.1.0-alpha.162 — Navegação

- Ajustes na engrenagem; barra inferior com três destinos, oculta em Ajustes.
- Retorno à seção anterior; compilação Android pendente.

# Uai Celular v0.1.0-alpha.161 — Correção de compilação

- Import de View restaurado no gráfico de Energia; compilação Android pendente.
- Ajustes e navegação sem alterações.

# Uai Celular v0.1.0-alpha.160 — Ajustes

- Central, busca, categorias, cabeçalhos e prévias dos temas em Compose.
- Compilação Android e validação visual pendentes.

# Uai Celular v0.1.0-alpha.159 — Energia

- Menu, avisos e ações Compose; resumo local mantém a composição entre leituras compatíveis.
- Build Android e testes visuais pendentes.

# Uai Celular v0.1.0-alpha.158 — Energia

- Integração visual do diagnóstico, avisos, títulos e estados vazios em Compose.
- Build Android e testes visuais pendentes.

# Uai Celular v0.1.0-alpha.157 — Energia

- Metas, alertas, comparação e configurações de coleta com componentes Compose.
- Build Android e teste visual pendentes.

# Uai Celular v0.1.0-alpha.156 — Energia

- Formulários de teste e XL4015 e filtros de histórico em Compose. Prévia de potência e validação.
- Build Android e teste em aparelho pendentes.

# Uai Celular v0.1.0-alpha.155 — Energia

- Sessões ativas, relatórios e seletor de gráficos reconstruídos em Compose.
- Corrente com eixo assinado e zero; detalhes copiáveis, CSV e compartilhamento mantidos.
- Build e teste em aparelho pendentes.

# Uai Celular v0.1.0-alpha.154 — correção de compilação

- Corrigidos no código os dois erros Kotlin do workflow 42, referentes à assinatura de permissões.
- Compose e sinais de energia preservados. Novo build Android pendente.

# Uai Celular v0.1.0-alpha.153 — nova geração Energia

- Resumo circular e métricas, seletores, opções de teste e linhas do histórico em Compose Material 3.
- Corrente e potência com sinais explícitos e zero neutro.
- Diálogos e relatórios existentes mantidos; build e teste visual pendentes.

# Uai Celular v0.1.0-alpha.152 — redesign etapa 5

- Paleta unificada nas ferramentas secundárias, inclusive AMOLED.
- Cabeçalhos, botões e cartões adaptáveis; ações e confirmações preservadas.
- Compilação e teste em aparelho pendentes.

# Uai Celular v0.1.0-alpha.151 — redesign etapa 4

- Resumo, testes e histórico de energia renovados.
- Seletores responsivos, métricas e gráficos maiores, filtros agrupados.
- Coleta, alertas, XL4015 e CSV preservados.

# Uai Celular v0.1.0-alpha.150 — redesign etapa 3

- Controlar: Visualização e mídia, Informações e Ações do aparelho; telemetria renovada.
- Monitorado: cartão do serviço, bloco de permissões e estados de captura mais claros.
- Cartões responsivos; sem novas permissões ou mudanças no protocolo.

# Uai Celular v0.1.0-alpha.149 — redesign etapa 2

- Navegação inferior, cabeçalho e cartão de conexão renovados.
- Gerenciamento do aparelho agrupado; ações responsivas e pesquisa global preservada.
- Sem alteração de protocolo, serviços ou permissões.

# Uai Celular v0.1.0-alpha.148 — redesign etapa 1

- Nova identidade visual em verde petróleo e superfícies neutras.
- Cartões, botões, atalhos e diálogos compartilhados modernizados; temas especializados alinhados, inclusive AMOLED.
- Reorganização individual e testes de interface em dispositivo ficam para próximas etapas. Funcionalidades, SDK e distribuição preservados.

# Uai Celular v0.1.0-alpha.147 — testes solares

- Na aba Bateria → Testes → Teste Solar, o aparelho local pode registrar manualmente leituras do XL4015, sem depender de sensores inexistentes.
- Exibe energia USB estimada em Wh somente para o tempo de potência mantida declarado; corrente líquida do Android permanece informação distinta.
- Médias assinadas preservam descarga líquida, e os intervalos sem sinal determinado não são classificados como ganho ou perda.
- Relatórios podem ser salvos como CSV com as amostras disponíveis; dados remotos permanecem resumidos.
- Nenhuma nova permissão, biblioteca, serviço ou função remota; os APKs continuam direto na Release e no artifact de fallback.

# Uai Celular v0.1.0-alpha.146 — busca pelas funções

- Toque na lupa à direita. O catálogo inclui funções de Controlar, Monitorado, Bateria, Mensagens e Ajustes.
- O resultado informa o caminho e abre a ferramenta ou indica o controle na seção correspondente. Opções que dependem do estado continuam aparecendo somente quando disponíveis.
- A indexação é local e não inclui SMS, chamadas, arquivos, contatos ou dados do outro celular.

# Uai Celular v0.1.0-alpha.145 — chamadas e avisos em tempo real

- Novo atalho Chamadas em Controlar → Mensagens. O próprio monitorado autoriza o histórico e os avisos em Ajustes → SMS e telefonia.
- O controlador pode ativar o modo em tempo real para avisos do Android de SMS e chamadas registradas, sem enviar conteúdo nas notificações. Filtros independentes em Ajustes → Notificações.
- O modo depende da conexão já pareada e de serviço visível. Não usa FCM nem funciona sem rota entre os aparelhos. Chamadas são informadas quando o Android registra a ligação, não enquanto ela toca.

# Uai Celular v0.1.0-alpha.144 — atualizações ao abrir
- Com verificação automática ligada, o app pesquisa ao abrir ou voltar. O botão **Verificar agora** também inicia o download se **Download automático** estiver ligado.
- **Configurações → Atualizações** acompanha status, progresso e liberação do botão Instalar. A instalação pede confirmação no próprio Android.
- O GitHub Releases continua com um APK direto. A atualização dentro do app exige APK assinado com o mesmo certificado da instalação e manifesto de atualização compatível.

# Uai Celular v0.1.0-alpha.143 — bateria mais enxuta

- Um cartão reúne percentual, estado, previsão e temperatura/corrente/potência líquidas da bateria. Horário e atualização remota estão numa linha.
- Ações secundárias no menu da bateria. Teste ativo tem atalho. Demais registros continuam no Histórico, com os filtros e a comparação existentes.
- Relatórios alternam Nível, Corrente e Temperatura em um gráfico e preservam detalhes e texto compartilhável. Leituras Android em unidades brutas continuam no diagnóstico.
- Previsões de descarga identificam 0% como destino. Sem leituras recentes ou coerentes, não se exibe previsão atual. Algoritmo, coleta e protocolo inalterados.
- Build Android e teste em dois aparelhos pendentes.

# Uai Celular v0.1.0-alpha.142 — correção da compilação dos testes
- Corrigida a incompatibilidade Double? / Double de três assertivas em BatteryPresentationMathTest após falha no workflow 32; sem mudança de funcionamento do aplicativo.

- Ativação em Ajustes → Bateria remota contínua, desativada por padrão; usa o mesmo serviço e notificação já existentes, ou inicia o modo controlador conectado quando nenhum outro modo estiver ativo.
- A tela Bateria separa leitura atual, ferramentas/alertas e resumos automáticos. Em descarga, valores positivos informados pelo Android passam a aparecer visualmente como saída da bateria, mantendo o valor bruto no diagnóstico.
- Guarda localmente somente a última leitura mínima, vinculada ao pareamento. Após 3 minutos sem resposta, exibe explicitamente que está desatualizada. Corrente com sinal conflitante é ocultada.
- Android pode interromper serviço; não há garantia de atualização contínua sob Doze. Compilação Gradle/Android e testes físicos pendentes.

# Uai Celular v0.1.0-alpha.139 — mensagens vinculadas ao pareamento

- Central Mensagens identifica a sessão por aparelho e credencial: trocar/reparear no mesmo IP não reaproveita dados antigos, indicadores de leitura ou respostas assíncronas.
- Atualizações rápidas revalidam o vínculo exato da tela aberta; ao detectar troca, a consulta é descartada e solicita-se reabrir a página.
- ADB Wi-Fi aceita apenas anúncios mDNS oficiais de conexão TLS do IP escolhido; nomes de serviço semelhantes são descartados.
- Encerrar Monitorado libera imediatamente a espera do sistema de eventos, preservando bateria e trabalhadores de rede.
- Código-fonte validado estaticamente e por JVM isolada; compilação Gradle/Android e teste real dos dois celulares ainda pendentes.

# Uai Celular v0.1.0-alpha.137 — correções ADB e central de mensagens

- Corrigida a seleção de conexão ADB via mDNS quando o host ainda não estiver informado; somente o serviço real de conexão TLS e o mesmo IP pareado podem ser candidatos.
- Notificações que abrem Mensagens limpam os dados temporários anteriores, sem exibir mensagens de outro aparelho enquanto uma nova consulta está sendo feita.
- Eventos de atualização de Mensagens descartam callbacks atrasados após troca de aparelho/chave.
- Permanecem autorização local e criptografia; atualizações rápidas só funcionam com a interface visível. Compilação Android e testes físicos pendentes.

# Uai Celular v0.1.0-alpha.136 — eventos locais e Energia

- Enquanto o controlador está aberto, novas notificações e SMS autorizados podem produzir avisos mais rápidos pela espera curta `eventWatch` na mesma rede e canal AES-GCM, sem incluir conteúdo de mensagens. Em segundo plano o intervalo continua sujeito ao JobScheduler.
- A central Mensagens pode atualizar por chegada de evento, com controle para desativar essa atualização. Eventos continuam filtrados no monitorado e o cursor não reexibe indiscriminadamente o passado.
- Energia → Acender tela passa a solicitar efetivamente o comando `wakeScreen` já disponível, com confirmação, autorização prévia no monitorado e sem desbloqueio.
- Conexões são limitadas, canceladas ao sair da Activity e revalidadas pela chave/host. Nenhuma porta adicional, sem novo foreground service ou permissão.
- Código-fonte preparado; compilação Android e testes físicos ainda não realizados nesta revisão.

# Uai Celular v0.1.0-alpha.135 — reforço de alertas remotos

- Em Ajustes → Notificações, escolher quais alertas o controlador exibirá: SMS, WhatsApp e WhatsApp Business, ou outros aplicativos elegíveis. A função geral segue desligada inicialmente e depende de consentimento no monitorado.
- Avisos que chegarem atrasados mostram a idade observada; consultas periódicas podem recuperar eventos com até 60 minutos ainda disponíveis em RAM, mas não garantem entregas imediatas.
- Verificação da chave de pareamento no retorno da tarefa em segundo plano, sem usar resultados após troca de dispositivo/chave. Cursores são por pareamento e reiniciados quando o usuário desliga/reativa os avisos.
- Para SMS recebidos, o alerta usa a hora local de chegada, sem confiar no relógio informado pela mensagem. Textos, remetentes e códigos continuam ausentes da notificação genérica.
- Sem alterações no protocolo cifrado, permissões do monitorado, serviços de câmera/ADB ou novos serviços/portas. Build Android e testes físicos em dois aparelhos pendentes.

# Uai Celular v0.1.0-alpha.134 — interface, sirene e eventos remotos

- Abre em Controlar com quatro abas, corrige áreas seguras no Android 16 e reúne os 12 comandos sob Funcionalidades.
- Substitui bipes por sirene de dois tons com tempo limitado; reorganiza Wi-Fi, Energia e Bloquear com confirmações preservadas.
- Notificações genéricas separadas para novos SMS e apps autorizados, opt-in no controlador, deduplicadas e sem textos sensíveis na notificação; entrega depende da conexão, consulta e restrições do Android.
- Notificação foreground enxuta: bateria local recolhida e bateria local/remota expandida, sem nome do aplicativo. Telemetria do remoto só aparece se recente.
- Mensagens por conversa recolhível; ADB diferencia pareado/desconectado e reconectando; Sobre traz Adriedson Lemos, Pix e site e histórico de versões.
- Mesma criptografia AES-GCM, WIRE_COMPAT alpha.111 e permissões locais; não adiciona novo serviço ou porta. Build/CI e teste em dispositivos pendentes.

# Uai Celular v0.1.0-alpha.133 — cópia de detalhes e número da linha

- Toque no valor com ícone de cópia em Detalhes do aparelho para copiar informações disponíveis individualmente; campos não informados ou não compartilhados permanecem não copiáveis.
- Mantido o botão Resumo técnico, adicionado Relatório completo para copiar todos os dados efetivamente recebidos do aparelho pareado. Se houver número autorizado, há confirmação adicional antes de copiar o relatório.
- Para copiar o número da linha, habilitar o compartilhamento opcional no monitorado e conceder READ_PHONE_NUMBERS. Android 8–12 usa a API legada sob permissão, Android 13+ usa SubscriptionManager; a operadora pode não fornecer nenhum número.
- Cópia local sinalizada como sensível para não mostrar prévia do Android 13+; a área de transferência não é um cofre. Criptografia, autenticação, atualização e controles anteriores preservados.
- Compilação Gradle/Android e validação em aparelhos reais pendentes.

# Uai Celular v0.1.0-alpha.132 — atualizações local e remota reforçadas

- Controlador pareado consulta etapa, percentual e necessidade de autorizar a instalação no celular monitorado. Após solicitação, pode acompanhar a transferência por 3 minutos, somente com a tela aberta.
- Cancelamento de download remoto protegido por opt-in local, sem operação de instalação; o instalador Android segue sendo aberto apenas com toque do usuário no próprio aparelho.
- No aparelho local, o status é reconciliado com o DownloadManager e a transferência pode ser cancelada ou tentada novamente. Verificação e download compartilham sincronização para evitar deadlock.
- Downloads continuam limitados a GitHub Releases com metadados válidos e somente são oferecidos para instalação após SHA-256, pacote, código e certificado compatíveis.
- Uma única pipeline CI, compatibilidade de protocolo e dados locais intactos. CI Android e dispositivos reais ainda pendentes.

## Histórico

# Uai Celular v0.1.0-alpha.131 — foto remota preparada em um passo

- Toque no próprio monitorado em **Ativar + Foto** (ou Fotografia remota) para iniciar o servidor e preparar a câmera em um único fluxo; Android poderá pedir CAMERA e notificação, conforme permissões já concedidas.
- Controlador: a tela de fotografia mostra status de prontidão consultado por snapshot autenticado e botão Verificar câmera, sem manter polling; estado ausente em versões antigas não impede a tentativa manual.
- A câmera continua fechada entre fotos, captura apenas JPEG após solicitação cifrada e mantém notificação própria com ação Parar. Nenhuma ativação silenciosa, rearme após reinício ou nova permissão.
- Mantidos Monitorado/Bateria separados, criptografia AES-GCM, WIRE_COMPAT alpha.111 e workflow único; falta compilação Android e teste físico com tela apagada.

## Histórico

# Uai Celular v0.1.0-alpha.130 — coleta local independente

- Novo modo **Bateria local contínua**, ativado manualmente pela aba Bateria ou em Ajustes: coleta bateria, temperatura, corrente, metas e sessões automáticas com a tela apagada sem abrir servidor remoto.
- Não há serviço duplicado: `MonitorService` compartilha um executor serial, agenda de amostras e ID de notificação entre os dois modos.
- As duas autorizações são independentes. O botão Parar bateria não desliga Monitorado e parar Monitorado não encerra a coleta local se ela estiver autorizada.
- Tipo Android specialUse declarado com uso informado; pode ser sujeito a análise para publicação Google Play. Não garante funcionamento se o Android interromper ou restringir serviços.
- Segurança, AES-GCM, consentimentos, atualização local do APK, WIRE_COMPAT e único workflow mantidos. CI Gradle/Android completo e testes em dois aparelhos pendentes.

## Histórico

# Uai Celular v0.1.0-alpha.129 — continuidade e recuperação do monitorado

- Inícios redundantes do serviço não reiniciam supervisor, coletor de bateria ou rastreamento de tempo.
- Tratamento defensivo da falha do Android ao atualizar a notificação foreground, com nova tentativa posterior.
- Diagnóstico de início, heartbeat, encerramento e recriação sem encerramento observado, com baixo volume de escrita e sem dados pessoais.
- Eventos de rede agora usam a conexão padrão do Android, evitando confusão com interfaces auxiliares.
- WakeLock de CPU e Wi-Fi seguem opcionais e desligados por padrão; rede ainda pode suspender no Doze.
- CI Android completo e medições com a tela apagada pendentes.

## Histórico

# Uai Celular v0.1.0-alpha.128 — conexão estável e WakeLock

- Nova página Ajustes → Conexão estável e WakeLock com diagnóstico de Doze, otimizações, economia de energia, rede, bloqueios de CPU e Wi-Fi.
- WakeLock parcial de CPU opcional (desligado, teste 30 min, ou enquanto Monitorado ativo). Wi-Fi Lock opcional e independente, com liberação ao parar o serviço.
- Lacunas superiores a 45 s no supervisor e eventos Android de rede são registrados como indícios, não diagnóstico definitivo de Doze.
- Ajustes de isenção abertos somente mediante ação local; sem pedir grant direto nem ativar funções remotas novas.
- Validação estática/JVM disponível; compilação Android completa e ensaio em aparelho ainda pendentes.

## Histórico

# Uai Celular v0.1.0-alpha.127 — preparação e prontidão remota

- Acesse **Monitorado → Preparar aparelho** ou **Ajustes → Preparar aparelho monitorado** para revisar quais funções estão prontas, precisam de configuração, estão desativadas ou exigem consentimento a cada sessão.
- O painel **Controlar** mostra um resumo obtido do snapshot autenticado e permite visualizar as orientações fornecidas pelo monitorado.
- Opção local para aceitar solicitação remota de consulta/download, desativada inicialmente; instalação sempre iniciada pelo próprio aparelho após autorização do Android.
- Acesso ao instalador de apps desta origem é guiado por configuração oficial; não há ativação automática ou contorno de permissões.
- Não são transmitidas coordenadas, listas de apps, SMS, tokens ou chaves nesse diagnóstico. A versão do protocolo permanece alpha.111.
- **Validação:** verificações locais; build completo GitHub Actions e dois dispositivos pendentes.

## Histórico: alpha.126

# Uai Celular v0.1.0-alpha.126 — diagnóstico e entrega de alertas

- Centraliza verificação de notificações de saúde, metas, conexão e atualização pronta, com estados de permissão, aplicativo e canais individuais.
- Os eventos de saúde/metas locais e remotas só são confirmados após aceitação pelo gerenciador Android. Uma tentativa bloqueada pode ser repetida enquanto o evento ainda é recente e relevante.
- Eventos de metas remotos também são processados durante a consulta autenticada da tela Controlar.
- Ajustes → Alertas e proteção: estado dos canais, histórico limitado e privado, abrir ajustes do sistema e envio manual de notificação de teste.
- "Aceita pelo Android" não significa visualizada, tocada ou lida. Nenhum compartilhamento sensível adicional foi introduzido.
- Mantidos serviço único, workflow único e `WIRE_COMPAT=0.1.0-alpha.111`. Build completo Android e testes reais de permissão/Doze/canais pendentes.

---

# Uai Celular v0.1.0-alpha.125 — notificação informativa local e remota

- Barra recolhida: percentual e temperatura observados no aparelho local; estado de carga e situação do monitoramento.
- Notificação expandida: corrente líquida observada, previsão de carga/autonomia quando válida, informações do Monitorado e última resposta autenticada do aparelho remoto selecionado.
- Última resposta não significa conexão permanente. Sem remoto pareado, indicar explicitamente a ausência.
- Reaproveita a coleta de bateria e o serviço foreground já existentes; a atualização visual limitada não acrescenta sondagens de rede ou serviço paralelo.
- Não muda autorização, acesso remoto, notificações de alerta, instalação de APK, AES-GCM ou `WIRE_COMPAT`.
- Pendente build Android completo e ensaios com tela apagada/Doze e redes instáveis.

---

# Uai Celular v0.1.0-alpha.124 — todos os comandos visíveis e menos recriações de UI

- **Controlar:** as oito "Outras funções" são sempre exibidas em grade abaixo dos quatro atalhos principais. Não existe mais botão para recolher comandos nem estado antigo de expansão.
- A grade responsiva continua com 1 a 4 colunas, rótulos acessíveis e pareamento obrigatório para executar ações.
- A seção de ações é reutilizada entre sondagens autenticadas quando aparelho, chave, eventos e apresentação permanecem iguais, diminuindo alocações na interface. O resumo de telemetria ainda é atualizado normalmente.
- Nenhuma alteração em permissões, protocolos criptografados, bateria, serviços de captura, assinatura ou atualizações automáticas.
- Verificações locais não substituem build Android completo e teste visual/físico.

# Uai Celular v0.1.0-alpha.123 — aparência e acessibilidade

- Adicionado tema **Preto AMOLED** com fundo preto e diálogos escuros coerentes; Claro, Escuro e Seguir o sistema preservados.
- Grades responsivas com fonte ampliada, botões de ação que passam para disposição vertical em telas estreitas, rótulos de atalhos com mais linhas e navegação ajustável.
- Sem alteração em captura, conexão criptografada, pareamento, controles remotos, testes de bateria, permissões ou atualização automática.
- Validação local estrutural/JVM; compilação Android e testes físicos ainda pendentes.

# Uai Celular — 0.1.0-alpha.122

**Correção do workflow 15:** corrigida falha de compilação Kotlin na interface compacta de histórico da Bateria, substituindo `minHeight` por `minimumHeight` em um `LinearLayout`. A altura mínima de 57 dp foi preservada.

**Sem alterações de comportamento remoto:** conexão autenticada, atualização online, testes solares, corrente, previsões, permissões e interface restante foram mantidos. Compilação Android e testes físicos da alpha.122 continuam pendentes.

## Histórico da alpha.121

# Uai Celular — 0.1.0-alpha.121

**Interface e permissões:** páginas internas de Configurações compactadas sem cartão externo; Central de Permissões agora por categorias Comuns, SMS, Especiais e Sessões, com estado real e botões explícitos. Permissões continuam opcionais conforme o uso e nenhuma função remota é ativada por grant.

**Atualizações online:** estado, verificações, download e instalação organizados de forma mais enxuta. Pedidos remotos continuam autenticados e limitados à consulta/download; instalar requer toque e confirmação no próprio Android.

**Diálogos e textos:** confirmações/seleções com menor rolagem e sem cards aninhados. Valores longos passam a se adaptar à largura e fontes grandes. Novidades mostram três destaques e histórico anterior com detalhes sob demanda.

**Compatibilidade:** sem alterações no protocolo AES-GCM, nas chaves, sessões, permissões declaradas, fontes de leitura, APK signing ou workflow único. Necessária validação no GitHub Actions e em dispositivos reais.

## Histórico da alpha.120

# Uai Celular — 0.1.0-alpha.120

**Bateria redesenhada:** indicador principal de nível e barra, grade adaptativa de corrente/temperatura/potência, histórico em listas, sessões com previsões e cobertura de leituras organizadas em painéis compactos. Gráficos continuam derivados de amostras reais, com lacunas identificadas, e relatórios detalhados acessíveis por toque. Os quatro testes e o controle remoto foram preservados. O protocolo e a assinatura não mudaram. A compilação Android e a validação física ainda são necessárias.

## Histórico de notas da alpha.119

# Uai Celular — 0.1.0-alpha.119

**Controlar e Monitorado mais compactos:** três indicadores no lugar de cartões grandes para telemetria, rede e temperatura; comandos remotos mantidos em grade; novo painel com três atalhos para Tela, Câmera e Foto no aparelho monitorado. A primeira ação de câmera/tela continua dependente de autorização local, e a fotografia precisa ser preparada no próprio aparelho.

**Melhorias de navegação:** status de acesso autenticado em bloco compacto, cabeçalho de conexão mais denso e diálogos de som/lanterna com informações agrupadas. Sem nova coleta de dados, permissões, serviços, Secrets ou workflows.

**Validação:** verificações estáticas não substituem build Android e testes reais de interface. Revisar 320/360/393 dp, escala de fontes e modo escuro, fluxo remoto e consentimentos no Android.

---

# Uai Celular — 0.1.0-alpha.118

**Redesenho visual compacto (primeira etapa):** telas Início, Controlar, Monitorado, Bateria e início de Configurações modernizadas com novos componentes, menores espaços vazios, estados legíveis e atalhos em 2 ou 3 colunas conforme tela/fonte. A barra fixa é menor e a tela Novidades exibe somente as três mudanças principais, com histórico acessível em Ajustes.

**Sem mudança de autorização ou rede:** QR, chaves AES-GCM, serviço, permissões, modos de bateria, alertas, atualização de APK e workflow único permanecem. Ainda requer build Android no GitHub Actions e ensaios reais de rolagem, fonte ampliada, acessibilidade e contraste.

---

# Uai Celular — 0.1.0-alpha.117

**Diagnóstico de conexão:** heartbeat autenticado leve, histórico de latência e falhas, barras de medições, tempo da última resposta e alerta após três verificações sem resposta, com aviso de recuperação. Em Configurações → Estabilidade da conexão ou no botão Diagnóstico do Controlar. Reconexão somente em endereços já pareados com credencial idêntica.

**Consumo:** sondagens enquanto visível, backoff progressivo e JobScheduler de 15 min opt-in em segundo plano (não é conexão permanente nem garantia de verificação pontual). Lacunas não entram no percentual como falhas; no modo Controlar reaproveita consultas existentes. Nenhum novo privilégio perigoso. Mesmo protocolo alpha.111, versão 117, workflow único.

**Validação:** testes isolados e análises locais; build Android completo, avisos de Android 13+ e testes físicos de quedas/reconexão pendentes.

# Uai Celular — 0.1.0-alpha.116

**Correção do workflow 9:** o código e os testes Kotlin compilaram, mas um teste executado falhou por comparar a versão atual do APK com o valor antigo `0.1.0-alpha.112`. Agora `AppVersionTest` usa o `BuildConfig` real do Gradle e mantém o marcador de protocolo independente. Nenhuma modificação no comportamento de produção além do incremento sequencial para alpha.116.

**Validação:** Gradle Android completo para alpha.116 e testes físicos ainda dependem de execução posterior. O fluxo único de Release foi preservado.

---

# Uai Celular — 0.1.0-alpha.115

**Correção do build 8:** reparado erro de compilação no teste Kotlin `BatteryHistoryMathTest.rateUsesElapsedTimeNotNominalPanelPower` (linha 14). O retorno anulável de `BatteryHistoryMath.rate` é validado com `requireNotNull`, mantendo o teste de valor esperado. Nenhuma funcionalidade de produção foi alterada; históricos, gráficos, estimativas, serviço remoto, atualizações e workflow único foram preservados.

**Validação:** o log da alpha.114 comprova a compilação principal Kotlin, mas interrompeu os testes; é preciso executar o workflow novamente para confirmar os testes e o APK alpha.115.

---

# Uai Celular — 0.1.0-alpha.114

- Histórico de bateria com filtros por tipo e período para o celular local ou pareado.
- Comparação de dois testes Labs concluídos com cobertura de observação e taxa em p.p./h; diferenças de céu, potência nominal e tela geram avisos, sem classificar como vencedor.
- Gráficos com horários e eixos para percentual, corrente e temperatura, sem interpolar lacunas ou leituras inválidas.
- Mais resumos autenticados para navegar no histórico remoto, mas poucos pontos de gráficos por consulta para preservar Wi-Fi e bateria.
- Continua sem dependência do Pulso Bateria, sem novo serviço/permissão e sem segundo workflow.
- Compilação Android e testes em dois dispositivos ainda pendentes.

# Uai Celular — 0.1.0-alpha.113

- Bateria: preservação da corrente líquida negativa mesmo durante CHARGING; diagnóstico de correntes instantânea/média/contador, com indicação da origem e sem supor potência solar.
- Sessões automáticas: cobertura efetivamente observada, corrente média temporal válida e histórico resumido na aba principal.
- Previsões para 80%, 90%, 100% e descarga combinam tendência recente e sessões históricas comparáveis quando há evidência; caso contrário permanecem indisponíveis.
- Mantidos o protocolo autenticado, atualização remota, workflow único, assinatura, permissões e versão sequencial.

- Separadas a versão instalada e a revisão do protocolo: alpha.111/112 podem compartilhar os recursos existentes sem exigir `versionName` idêntico; versões mais antigas não são garantidas.
- Agendamento de consultas mais frequentes: 30 minutos, 1, 3, 6, 12 ou 24 horas, com padrão de 1 hora e consulta de recuperação ao abrir o app.
- Gerenciamento por aparelho pareado: estado remoto, verificação no GitHub e download remoto via canal AES-GCM, sujeito a permissão local específica, proteção de bateria e limites antiabuso.
- Instalação sempre iniciada no próprio aparelho pelo usuário; servidor remoto não possui comando de instalação.
- Transferência do APK pelo Wi-Fi local ainda não implementada.

# Uai Celular — 0.1.0-alpha.111

**Atualizações online integradas:** o app consulta versões publicadas no GitHub, baixa em segundo plano pelo DownloadManager (quando permitido pela rede e bateria) e avisa quando o APK estiver verificado. O usuário autoriza localmente a instalação oficial no Android. A instalação nunca é remota ou silenciosa.

A tela **Configurações → Atualizações** inclui busca manual, download manual, horários aproximados de 6/12/24 h, preferências de rede não tarifada e proteção de bateria. APK só é elegível se a Release possuir o manifesto `uai-celular-update.json` gerado com a assinatura estável. Verificação de hash SHA-256, pacote, versão e certificado. O workflow de GitHub Actions continua único.

**Limitações:** conexão à internet para verificar/baixar; Wi-Fi de transferência entre aparelhos ainda não implementado. Instalações assinadas com certificados diferentes não atualizam entre si. Necessário testar GitHub Actions completo, DownloadManager e instalador nos aparelhos.

---

# Uai Celular — 0.1.0-alpha.110

Central de permissões com primeira instalação guiada, solicitações Android e atalhos para acessos especiais, banner de pendências e SMS separado. Não altera o serviço remoto nem permite controle sem autorização local.

**Correção do build 3:** a etapa `:app:testDebugUnitTest` executou 183 testes e falhou em um teste de QR por usar a antiga porta 37841. A versão 109 testa a adulteração da porta real declarada no protocolo (37842), exigindo que os casos negativos sejam de fato diferentes do QR válido. O esquema de QR foi atualizado de `uaicelular://` para `uaicelular://`; gere novo QR e use esta versão nos dois aparelhos.

Mantidos o workflow único, versão estrita nos dois aparelhos, autenticação AES-GCM, coleta de bateria e controle remoto. Build Gradle completo e uso em dois dispositivos ainda precisam ser confirmados.

---

# Uai Celular — 0.1.0-alpha.108

**Correção de compilação:** resolve o erro `BatteryScreenUi.kt:506` no compartilhamento de sessão automática de bateria (colisão entre variável `type` e `Intent.type`).

**Um único workflow:** somente `push` na branch `main` aciona a compilação e publicação. Eventos `pull_request` e `workflow_dispatch` deixaram de disparar o mesmo job; uma nova atualização cancela uma execução anterior ainda em curso.

**Sem mudança de dados ou protocolo:** mantém a identidade `alsistemas.uaicelular`, porta 37842, autenticação AES-GCM e compatibilidade estrita de versões. Para comunicação, os dois celulares devem usar alpha.108.

**Validação:** os dois logs da alpha.107 apontam a mesma falha no mesmo commit. A alpha.108 precisa ser compilada no GitHub Actions; um teste estrutural local não substitui o APK real.

---

# Uai Celular — 0.1.0-alpha.107

**Nova identidade:** `alsistemas.uaicelular`, APK `UaiCelular-v0.1.0-alpha.107.apk` gerado pela CI. Esta versão é instalada separadamente do aplicativo anterior; faça o pareamento novamente em ambos os telefones. Não exclua a instalação antiga antes de resgatar relatórios relevantes, pois dados internos e chaves de pareamento não são migrados.

A aba Bateria agora inclui sessões automáticas de carga/descarga, previsões baseadas em percentuais observados, histórico, metas de bateria e alertas de temperatura configuráveis local ou remotamente. Os quatro testes Labs continuam disponíveis e a conclusão de carga em 100% foi fortalecida. Os resultados são medidos pelo próprio aparelho e consultados na rede local autenticada; sem exigir Pulso Bateria. O painel solar só é medido de verdade com instrumentação externa.

**Importante:** a comunicação exige Uai Celular alpha.107 nos dois celulares. O serviço usa porta TCP 37842; não reutiliza dados e chaves internas do app anterior. Alertas remotos em segundo plano dependem da configuração e de consultas do Android; não há promessa de tempo real após desconexão. Um build completo pelo GitHub Actions e testes físicos ainda precisam ser confirmados.

---

# Uai Celular v0.1.0-alpha.106 · Bateria e testes remotos

A barra inferior passa a conter cinco destinos: Início, Controlar, Monitorado, Bateria e Ajustes. Bateria alterna entre o aparelho atual e um monitorado pareado.

Com o serviço Monitorado ativo no aparelho de origem, agora é possível iniciar e finalizar testes Solar, Elétrico, Consumo e Carga Automática. As sessões são armazenadas localmente no dispositivo medido; o controlador recebe relatórios e medições mediante pedidos autenticados pela chave de pareamento, não pela instalação do Pulso Bateria. Há gráficos, temperatura, corrente média válida, duração e períodos desconhecidos quando faltam amostras.

Os dados do Android representam **corrente e potência líquidas da bateria**, não a produção elétrica real do painel solar. O campo W do painel é nominal/declarado pelo usuário. Em nenhum caso o aplicativo inventa medições durante interrupções, e os relatórios permanecem no armazenamento privado do monitorado até serem explicitamente compartilhados.

Requer versão alpha.106 instalada em **ambos** os aparelhos. Não foi confirmado APK compilado em hardware nem validação do servidor em rede física neste ambiente.

---

# Uai Celular v0.1.0-alpha.105 · Interface para smartphones

Nesta versão, a interface Início e Controlar foi redesenhada com foco em celulares. Há uma barra inferior fixa com Início, Controlar, Monitorado e Ajustes; os dados do aparelho e os comandos são organizados em cartões maiores, com quatro acessos rápidos e oito funções expansíveis.

Aparelhos salvos não são apresentados como permanentemente conectados. Permissões locais, autenticação e confirmações dos módulos existentes não foram alteradas.

**Instale a mesma versão nos dois aparelhos.** Validação de compilação Android na CI e teste real de UI continuam necessários antes de considerar esta versão aprovada para uso diário.

# Uai Celular v0.1.0-alpha.104 · Estabilidade de conexão

- Recuperação do listener fecha sockets em execução e enfileirados.
- Janela de notificações de acesso restringe o estado em memória aos acessos autenticados ainda recentes.
- Respostas recebidas de chave removida ou alterada não atualizam o controlador.
- Regressões locais adicionadas; build Android e testes reais em dois celulares pendentes.

# Uai Celular v0.1.0-alpha.103 · Desempenho e acabamento

- Modo Monitorado mantém rolagem e cartões estáveis nas consultas em que nada mudou, reduzindo atualizações desnecessárias de layout.
- Corrigida a dupla programação do ciclo de atualização de estado de 5 s e agrupados eventos autenticados consecutivos sem perder a expiração dos acessos.
- Busca de Configurações responde com índice local e atualizações agrupadas (120 ms), sem modificar autorizações; limpar busca responde imediatamente.
- Botões de conexão com áreas de toque maiores e sem alteração de comandos.
- Mesma versão exigida nos dois aparelhos. Testes estáticos locais não substituem compilação e medição reais no Android.

# Uai Celular v0.1.0-alpha.102 · Configurações e diálogos

- Índice de configurações compacto, sem título duplicado, com ícones, contagem de resultados e busca que pode ser limpa com um toque.
- Estado de permissões Android de câmera, localização e notificações acessível no topo; não presume serviços ativos ou conteúdo compartilhado.
- Escolha de perfil GPS modernizada e claramente associada a bateria/autonomia; não aplica nova seleção até o toque.
- Janelas de confirmação e seleção responsivas, preservando controles de privacidade e autenticação.
- Instale a mesma versão nos dois aparelhos após conferir o build Android no GitHub Actions. Compilação completa e aparência em aparelho físico ainda pendentes.

# Uai Celular v0.1.0-alpha.101 · Tela inicial e Modo Monitorado

- Novo painel inicial com estado de monitoramento local e atalhos legíveis.
- Aparelhos salvos exibem data de acesso anterior sem sugerir conexão atual.
- No monitorado, tela, câmera e foto têm cartões com ícone, estado e ação separada; permissões aparecem em resumo claro.
- Indicador de acesso recente distingue autenticação ocorrida de conexão permanente.
- Mantidos MediaProjection, autorização local, parada visível, ADB/TLS, AES-GCM, permissões e confirmações existentes.
- Verificações estáticas locais; build Android completo e inspeção física pendentes.

# Uai Celular v0.1.0-alpha.100 · Correção do build 87

- `MonitorScreenSkin.kt` corrigido em três usos de `foreground`: `TextView`, `Button` e `ImageView` agora usam explicitamente a cor `Int` do kit visual, em vez do `Drawable` herdado de `View`.
- Resolvida a causa dos erros mostrados em `:app:compileDebugKotlin` no workflow "Gerar APK e Release 87".
- Mantidas as mesmas cores e o design; comportamento remoto, AES-GCM, ADB, permissões e confirmações inalterados.
- Adicionada regressão ao verificador. Build Android real ainda depende de GitHub Actions.

# Uai Celular v0.1.0-alpha.99 · Correção do build 86

- Corrigido o atributo inválido `android:windowDimAmount` nos temas de diálogo, responsável pela falha AAPT2 em `:app:processDebugResources` da alpha.98.
- Os estilos claro e escuro continuam com a mesma cor de fundo, arredondamento e intensidade de escurecimento usando `android:backgroundDimAmount`.
- Adicionada verificação automática de regressão para o recurso XML.
- Funcionalidades, criptografia, permissões e interface das versões anteriores preservadas.
- Validação Gradle Android e teste em dispositivo permanecem pendentes até nova execução do workflow.

# Uai Celular v0.1.0-alpha.98 · Conexão, pareamento, detalhes e ADB

- Tela de controle com estado de conexão compacto, latência e hora da última consulta já obtidas de respostas reais.
- Pareamento via QR, chave manual e aparelhos salvos com escolhas mais claras; sem alteração de segurança nem de credenciais.
- Detalhes do aparelho e página ADB adotam `MonitorScreenSkin`, cabeçalhos com ícones e cartões mais compactos.
- Fluxos críticos de ADB permanecem protegidos por conexão pareada e confirmação.
- Testes locais não substituem compilação Gradle nem ensaios reais no Android.

# Uai Celular v0.1.0-alpha.97 · Tela remota, mensagens e notificações

- Ver tela: cabeçalho padronizado, controles de captura mais compactos e painel de sessão com informações de status e canal.
- Mensagens e notificações: apresentação renovada, grupos com identificação melhor, cartões separados e avisos discretos sobre leitura protegida e temporária.
- Edição de resposta: diálogo central com o kit visual, validação de campos, filtro de conteúdo sensível e confirmação explícita antes de envio.
- Preservados MediaProjection, permissões SMS/notificações, AES-GCM, funcionamento local e todos os botões de interrupção.
- Sintaxe Kotlin e verificações locais não substituem Gradle/Android nem testes em aparelhos reais.

# Uai Celular v0.1.0-alpha.96 · Modernização de captura e localização

- Sistema de aparência compartilhado para telas especializadas, com cabeçalhos, cartões e botões coerentes com o painel principal.
- Fotos: apresentação e estado de captura mais claros, preservando a foto única por solicitação, autorização local de câmera e o salvamento opcional.
- Câmera ao vivo e abertura no monitorado: cores vinculadas ao tema, prévia mais organizada e ações compactas; sem alteração no protocolo JPEG e sem gravação automática.
- Mapa: cabeçalho e botões seguem os mesmos componentes do restante do aplicativo, mantendo precisão, idade da leitura e consultas autenticadas.
- Nenhuma permissão, comando remoto, par de chaves, autorização ou confirmação sensível foi ampliada.
- Verificações locais não equivalem à compilação Gradle nem aos testes físicos no Android.

# Uai Celular v0.1.0-alpha.95 · Menus e Configurações modernizados

- Novo componente reutilizável de menu inferior com ícones, títulos, subtítulos, contraste claro/escuro e altura adaptada.
- Ações de arquivos, seleção de ordenação e gerenciamento de downloads interrompidos migrados para o novo menu.
- Menu de aplicativos modernizado, identificando ações que dependem de ADB.
- Página Configurações com cabeçalho visual, grupos compactos e ícones destacados.
- Confirmações de exclusão, reinicialização e parada continuam obrigatórias, sem enviar comandos automaticamente.
- Build Android e inspeção de aparência em dispositivo pendentes.

# Uai Celular v0.1.0-alpha.94 · Identidade visual e energia

- Componentes visuais reutilizáveis (cabeçalhos, ações, chips, avisos, botões e cartões compactos).
- Energia e manutenção redesenhada: diálogo central, aparelho identificado, bloqueio, acender tela e reiniciar Android, com destaque para requisito ADB e aviso de segurança.
- Novos temas dos diálogos nativos no modo claro e escuro. Notificações e confirmações da MainActivity reformuladas.
- Mantidas as autorizações de cada operação, confirmações e regra de nunca desligar completamente o aparelho remotamente.
- Próximas telas candidatas ao novo kit: arquivos, aplicativos, câmera, mapas e configurações. Este release não transforma automaticamente todos os diálogos dessas telas em painéis personalizados.
- Build Gradle Android e visualização no dispositivo pendentes.

# Uai Celular v0.1.0-alpha.93 · Localização dinâmica

- Consulta autenticada **somente de localização** (`locationSnapshot`), reduzindo trabalho no servidor sem contornar autorização nem forçar leitura GNSS nova.
- Novo painel de localização com indicadores de conectividade e estado do GPS que não confundem coordenada antiga com posição atual.
- Mostra última resposta, idade do fix, precisão e tempo da requisição; modo **Acompanhar** faz pedidos a cada 3 segundos somente com a tela aberta.
- A posição muda apenas quando o Android monitorado dispõe de um novo fix; consulta de 3 s não garante GPS a cada 3 s.
- Compilação Gradle e teste em dois aparelhos pendentes.

# Uai Celular v0.1.0-alpha.91 · Termometria detalhada

- Janela central ao tocar Bateria ou Temperatura, com leituras reais e fontes identificadas.
- Android: bateria, estado térmico, margem térmica e ambiente se houver sensor.
- ADB opcional para host previamente pareado: enumera as zonas expostas via `dumpsys thermalservice`, sem comando remoto arbitrário, root ou acesso a dados pessoais.
- Leituras indisponíveis não são inferidas; validação Android completa ainda pendente.

# Uai Celular v0.1.0-alpha.90 · Correção de compilação do menu de arquivos

## Alterações
- Corrige o erro do GitHub Actions `Gerar APK e Release 82`: `RemoteFilesActivity.kt:604-606`, `scroll` indefinido e tentativa de chamar métodos de `AlertDialog?` sem garantir não nulidade.
- O menu inferior passa a possuir uma `ScrollView` local com seu conteúdo; a instância `dialog` de tipo não nulo é usada para mostrar e configurar a janela.
- Mantidos os recursos da alpha.89: Downloads/Uai Celular, gerenciamento de arquivos próprios, grade de três colunas, novas Configurações, AES-GCM e SHA-256.

## Validação
- Verificação sintática/estrutural local não substitui `:app:compileDebugKotlin` real. Reexecutar a CI e instalar a alpha.90 em ambos os aparelhos.

# Uai Celular v0.1.0-alpha.89 · Menus modernos e Downloads fixos

## Novidades
- **Downloads/Uai Celular** criado automaticamente no Android 10+; essa é a única pasta de transferência padrão nos dois aparelhos, sem seletor de pasta.
- Listagem remota restrita a arquivos próprios que o app criou no MediaStore, filtrados por proprietário do pacote e caminho relativo. Não há acesso oculto aos downloads de outros aplicativos.
- Operações autenticadas disponíveis sobre arquivos próprios: download, upload, renomeação, movimentação, cópia, lixeira e exclusão confirmada; diretórios vazios podem ser criados e removidos.
- Modernização de diálogos temáticos em várias telas e menu inferior para ações de arquivo. Mantida grade de 3 colunas.
- Validação e publicação SHA-256, retomada privada de downloads e versão exata nos dois aparelhos preservadas.

## Limitações
- Transferência na modalidade fixa requer Android 10+. Os arquivos que eram acessíveis via árvore SAF na alpha.88 NÃO migram automaticamente. É necessário enviá-los ao Uai Celular como arquivos específicos.
- Arquivos pessoais de outros apps em Downloads não aparecem na pasta remota sem autorização específica; nenhum bypass de privacidade/segurança do Android.
- Compilação Android completa e testes reais não disponíveis nesta entrega.

# Uai Celular v0.1.0-alpha.89 · Painel em 3 colunas e Configurações pesquisáveis

## Novidades
- Painel compacto com **12 funções em 3 colunas**, mantendo toque e acessibilidade. Detalhes na barra do aparelho.
- Configurações agrupadas em seis áreas com pesquisa local instantânea (aceita acentos) e navegação para as opções atuais.
- Avisos e confirmações centrais em diálogos temáticos compactos. Permissões e consentimentos não foram relaxados.
- Tempo de requisição autenticada em milissegundos junto à última resposta. O relógio da última observação remota permanece distinto.

## Limites
- O intervalo de atualização ainda é de 15 s; RTT mede a duração total da chamada, não velocidade de rede pura.
- Telas especializadas e alguns menus herdados ainda usam diálogos Android e são candidatos às próximas versões.
- Android Gradle completo e testes visuais reais pendentes. Instalar a mesma versão nos dois celulares.

# Uai Celular v0.1.0-alpha.87 · Mapa visível e modo recuperação de GPS

## Novidades
- Mapa interno agora renderiza blocos OSM da região de referência mesmo sem resposta GPS, com aviso de **nenhuma posição remota** e sem marcador inventado. Mantém consentimento de blocos online por controlador/aparelho e atribuição.
- Área de status sobe acima do mapa; cartão e textos mais compactos. Consultas automáticas ficam ligadas enquanto a tela estiver aberta e podem ser desligadas.
- No aparelho monitorado, opção **Ativar recuperação automática** com configuração local única. A sessão de localização permanece em primeiro plano com notificação e ação Parar, mesmo após apagar a tela.
- Tentativa de restaurar GPS por boot/reinício do MonitorService SOMENTE quando modo recuperação e permissões Android, inclusive acesso de localização em segundo plano, foram previamente autorizados. O usuário pode abrir Configurações do Android para conceder "Permitir o tempo todo". Serviço pode não ser restaurado conforme Android/fabricante.
- Consulta autenticada não solicita outra autorização do monitorado. Falha de rede pode manter nesta tela um marcador anterior somente com aviso **não ao vivo**.

## Limitações
- O GPS do Android não é ligado remotamente; instalar e autorizar ainda exige acesso físico uma única vez. Nenhum comando escondido ativa GPS.
- O app não tem serviço público de internet: fora da LAN/VPN não poderá localizar o celular desaparecido. O modo não funciona após desinstalação, force-stop, perda de permissão ou sem energia/conectividade.
- Permissão ACCESS_BACKGROUND_LOCATION requer declaração adicional e pode limitar publicação Google Play. Testes Gradle/Android/boot nos Redmi estão pendentes.
- Para transmissão de fotos, as regras separadas de câmera não mudaram.
