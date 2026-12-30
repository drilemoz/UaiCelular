package alsistemas.uaicelular.ui

import android.app.AlertDialog
import alsistemas.uaicelular.core.SettingsStore
import alsistemas.uaicelular.diagnostics.CrashJournal
import alsistemas.uaicelular.transport.AppVersion

/** O modal mostra apenas novidades da versão atual. O histórico longo é opcional. */
internal fun MainActivity.showVersionNewsIfNeeded() {
    CrashJournal.stage = CrashJournal.Stage.NEWS
    try { coreAutoNotice() } finally { CrashJournal.stage = CrashJournal.Stage.RUNNING }
}

internal fun MainActivity.showVersionNews() {
    val store = br.dev.alsistemas.core.CoreStore(this)
    val previous = store.previousVersion(SettingsStore.seenNewsVersion(this), AppVersion.NAME)
    val notes = alsistemas.uaicelular.updates.UpdatePreferences.getString(this, "release_notes_${alsistemas.uaicelular.BuildConfig.VERSION_CODE}")
    val dialog = corePopup("Novidades da versão") { close ->
        androidx.compose.material3.Text(coreName())
        androidx.compose.material3.Text("Anterior: ${previous.ifBlank { "Não registrada" }} → Atual: ${AppVersion.NAME}")
        SettingsCurrentNewsContent(AppVersion.NAME, currentVersionNews)
        if (notes.isNotBlank()) {
            androidx.compose.material3.Text("Notas oficiais do GitHub")
            androidx.compose.material3.Text(alsistemas.uaicelular.updates.UpdateRules.latestNotes(notes))
        } else androidx.compose.material3.Text("Notas locais desta versão. Notas online não armazenadas.")
        if (store.flag("donationsEnabled") && !store.optionalDisabled) {
            androidx.compose.material3.Text("Apoie voluntariamente o desenvolvimento independente.")
            androidx.compose.material3.TextButton(onClick = { close(); showCoreDonation() }) { androidx.compose.material3.Text("Apoiar") }
        }
        androidx.compose.material3.OutlinedButton(onClick = { close(); openSettingsModule(); openSettingsSection("news") }) { androidx.compose.material3.Text("Histórico completo") }
        androidx.compose.material3.Button(onClick = close) { androidx.compose.material3.Text("Continuar") }
    }
    if (dialog.isShowing) {
        coreAnnouncementShown = true
        store.acknowledge(AppVersion.NAME)
        SettingsStore.markNewsSeen(this, AppVersion.NAME)
    }
}

internal fun MainActivity.renderVersionHistory(layout: android.widget.LinearLayout) {
    layout.addView(energyCompose {
        SettingsNewsContent(AppVersion.NAME, currentVersionNews, previousVersionNews,
            onCurrent = { showVersionNews() },
            onDetail = { title, detail -> showVersionNewsDetail(title, detail) })
    })
}

internal fun MainActivity.showVersionNewsDetail(title: String, detail: String) {
    val (wrapper, layout) = dialogWrapper()
    lateinit var dialog: AlertDialog
    layout.addView(energyCompose {
        SettingsNewsDialogActions(
            content = { SettingsNewsDetailContent(title, detail) },
            primaryLabel = "Fechar",
            onPrimary = { dialog.dismiss() }
        )
    })
    dialog = themedPopup(this).setView(wrapper).create()
    showManagedDialog(dialog)
}

internal val currentVersionNews = listOf(
    "Localização" to "Mapa em tela cheia, painel simples e guia para ativar o GPS no outro celular."
)

internal val previousVersionNews = listOf(
    "Notificações (alpha.227)" to "Todos os apps sem precisar selecionar.",
    "Mensagens renovadas (alpha.226)" to "Ícones no topo e quatro abas.",
    "Visual renovado (alpha.225)" to "Popups inferiores e listas em cartões.",
    "Energia renovada (alpha.224)" to "Porcentagem na barra de status e testes com ícones.",
    "Energia e histórico (alpha.223)" to "Sessão em cards e histórico agrupado.",
    "Busca automática (alpha.222)" to "Pareamento na rede local com aceite no monitorado.",
    "Aba Monitorado (alpha.221)" to "Botões lado a lado e preparação no ícone do topo.",
    "Atualizações automáticas (alpha.220)" to "Corrigido o endereço onde o app procura novas versões.",
    "Tela Controlar (alpha.219)" to "Temperatura e Wi‑Fi ao lado da bateria; preparação no ícone de escudo.",
    "Versão alpha.218" to "Correção na geração do APK e documentação atualizada.",
    "Nome do aplicativo (alpha.217)" to "Rótulo Uai Celular fixado no aplicativo.",
    "Uai Celular (alpha.214)" to "Novo nome e pacote alsistemas.uaicelular.",
    "APK sob demanda (alpha.213)" to "Geração manual do APK no GitHub Actions.",
    "Uai Celular (alpha.212)" to "Nova identidade do aplicativo e pacote alsistemas.uaicelular.",
    "Notificação de bateria (alpha.211)" to "Percentual, temperatura e corrente líquida com sinal; previsão e remoto sem repetição.",
    "Energia (alpha.210)" to "Formulários de teste, atalhos de potência, ações compactas e relatório resumido.",
    "AL Sistemas Core (alpha.209)" to "Central Sobre, doações, apoiadores, comunicados e catálogo institucional com configuração offline.",
    "Histórico e testes (alpha.208)" to "Sessões locais por eventos, testes compactos e aviso inferior.",
    "Atualizações online (alpha.207)" to "Consulta de releases grandes com paginação adaptativa; assinatura e verificação do APK mantidas.",
    "Energia compacta (alpha.206)" to "Navegação em quatro itens, filtros por ícones e pesquisa nos cabeçalhos.",
    "Controlar compacto (alpha.205)" to "Conectar no topo, quatro atalhos por linha e Energia na abertura.",
    "Recuperação e diagnóstico (alpha.204)" to "Aviso persistente após falha, exportação local do TXT em Downloads e novo ícone adaptativo.",
    "Atualizações na tela principal (alpha.203)" to "Aviso de versão disponível, progresso de download e botão Instalar. Consulta automática a cada dois minutos enquanto o app está em uso.",
    "Diagnóstico de erros (alpha.202)" to "Relatório local de falhas, histórico Android e recuperação sem apagar os dados. Ajuste na configuração das janelas Compose.",
    "Permissões mais compactas (alpha.201)" to "Ações lado a lado, categorias adaptáveis, resumo numérico, lista agrupada e cabeçalho fixo com pesquisa. Autorizações e confirmações mantidas.",
    "Revisão final do redesign (alpha.200)" to "Cartões de Ajustes mais destacados, pesquisa com botão compacto para limpar e descrição dos quatro temas atualizada.",
    "Acabamento visual (alpha.199)" to "Paleta dos componentes nativos e diálogos alinhada ao Material 3, formas compartilhadas e textos de cabeçalhos e seletores sem limite fixo de linhas.",
    "Ferramentas internas (alpha.198)" to "Estado local, acesso recebido e campos de detalhes técnicos com Material 3. Confirmações e autorizações preservadas.",
    "Gerenciadores (alpha.197)" to "Cartões de arquivos e aplicativos em Compose, grade adaptável e filtros sincronizados.",
    "Ajustes: padronização das páginas (alpha.196)" to "Permissões, preparação, conexão, localização, diagnóstico e atualizações com cartões e ações Material 3. Autorizações e dados preservados.",
    "Ajustes: seis páginas (alpha.195)" to "Notificações, aplicativos, SMS e telefonia, bloqueio, tela e recuperação com cartões Material 3 e estados explícitos.",
    "Gráficos de Energia (alpha.194)" to "Eixos mais legíveis, altura adaptada à fonte e linha zero tracejada para distinguir entrada e saída de corrente.",
    "Tipografia compartilhada (alpha.193)" to "Hierarquia de títulos, indicadores, textos e rótulos em Compose, com tamanhos escaláveis e espaçamento de linhas mais legível.",
    "Paleta Material 3 unificada (alpha.192)" to "Cores coerentes nos componentes Compose, superfícies AMOLED próprias e prévias sincronizadas com o tema real.",
    "Avisos informativos em Compose (alpha.191)" to "Cabeçalhos acessíveis, textos legíveis e botão Material 3; confirmações de ações permanecem inalteradas.",
    "Acabamento das janelas de novidades (alpha.190)" to "Ações Material 3 em largura integral; confirmação de leitura e histórico preservados.",
    "Intervalo de atualizações locais (alpha.189)" to "Seletor Material 3 com opção atual destacada, acessibilidade e cancelamento sem alteração.",
    "Pesquisa global em Compose (alpha.188)" to "Lista de resultados Material 3, contagem acessível e estado vazio; campo de pesquisa e destinos preservados.",
    "Navegação principal em Compose (alpha.187)" to "Barra inferior Material 3 e cabeçalhos de Controlar e Monitorado, preservando as rotas e Ajustes na engrenagem.",
    "Monitorado: acabamento visual (alpha.186)" to "Compartilhamento e avisos locais em Compose, preservando os estados, ações e consentimentos existentes.",
    "Monitorado: acessos autenticados (alpha.185)" to "Lista e detalhes em Compose, com distinção entre consultas recentes e último registro disponível; confirmações existentes preservadas.",
    "Monitorado: ações locais (alpha.184)" to "Botões locais em Compose, com destaque para interromper o monitoramento; condições e ações existentes preservadas.",
    "Monitorado: permissões e preparação (alpha.183)" to "Painel local em Compose, com estados individuais de uso e localização e os mesmos destinos de revisão.",
    "Monitorado: estado local (alpha.182)" to "Painel de estado do monitoramento em Compose, distinguindo quatro situações sem alterar autorizações.",
    "Controlar: falhas de conexão (alpha.181)" to "Aviso e diagnóstico em Compose, com ações existentes e indicação de falha mesmo ao reabrir com dados armazenados.",
    "Controlar: cartões auxiliares (alpha.180)" to "Preparação, alertas de saúde e atividade recente com a identidade visual Compose.",
    "Controlar: ferramentas (alpha.179)" to "Grade responsiva de ferramentas em Compose, com categorias e pareamento preservados.",
    "Controlar: cabeçalho (alpha.178)" to "Aparelho selecionado, estado de conexão e ações em Compose.",
    "Controlar: informações do aparelho (alpha.177)" to "Painel de bateria, temperatura e rede em Compose, com origem da leitura explícita.",
    "Busca agrupada nos Ajustes (alpha.176)" to "Resultados organizados por categoria, com contagem por grupo e os mesmos destinos existentes.",
    "Acessibilidade dos Ajustes (alpha.175)" to "Cabeçalhos semânticos, busca com ação no teclado, contagem de resultados anunciável e setas decorativas ocultas do leitor de tela.",
        "Detalhes de novidades (alpha.174)" to "Histórico compacto, detalhes em Compose com texto selecionável e estado vazio de busca renovado.",
        "Navegação dos Ajustes (alpha.173)" to "Categoria e pesquisa preservadas ao voltar de páginas internas; retorno em etapas e cabeçalho único.",
        "Aparência (alpha.172)" to "Prévia dos quatro temas, seleção temporária e aplicação explícita.",
        "Arquivos e armazenamento (alpha.171)" to "Página informativa em Compose, com pasta fixa, privacidade e limites de transferência.",
        "Som e lanterna (alpha.170)" to "Autorizações locais em Compose, com estado explícito, revisão e revogação; confirmações existentes preservadas.",
        "Segurança (alpha.169)" to "Página em Compose com proteção de credenciais e revogação de acessos destacadas; confirmação e mecanismos existentes preservados.",
        "Bateria local contínua (alpha.168)" to "Página de ajustes em Compose com estado observado, preferência local e acesso a Energia pela navegação principal.",
        "Alertas e proteção (alpha.167)" to "Estado local, preferências e diagnóstico de notificações em Compose, com regras e confirmações preservadas.",
        "Estabilidade da conexão (alpha.166)" to "Relatório visual em Compose com disponibilidade observada, latência e histórico de sondagens.",
        "Diagnóstico local (alpha.165)" to "Indicadores de serviço, rede, permissões e recuperação agrupados em Compose. Autorizações preservadas.",
        "Atualizações locais (alpha.164)" to "Status do APK, ações e preferências automáticas em Compose. Confirmação local preservada.",
        "Sobre e Novidades (alpha.163)" to "Páginas em Compose, informações atualizadas e histórico pesquisável com expansão sob demanda.",
        "Ajustes (alpha.162)" to "Engrenagem nas três telas principais, retorno à seção anterior e retomada da atualização de Energia.",
        "Correção (alpha.161)" to "Import do gráfico de Energia restaurado.",
        "Ajustes (alpha.160)" to "Central, pesquisa e temas em Compose.",
        "Energia (alpha.159)" to "Menu Compose e resumo local com atualização por estado.",
        "Energia (alpha.158)" to "Diagnóstico elétrico, avisos, títulos e estados vazios em Compose; valores brutos e cálculos preservados.",
        "Energia (alpha.157)" to "Metas, alertas, comparação e configurações de coleta em Compose.",
        "Energia (alpha.156)" to "Formulários, leituras XL4015 e filtros em Compose.",
        "Energia (alpha.155)" to "Sessões, relatórios e gráficos com sinais + e −.",
        "Correção de compilação (alpha.154)" to "Compatibilidade do retorno de permissões com ComponentActivity.",
        "Energia (alpha.153)" to "Resumo circular, seletores, testes e histórico em Compose; sinais + e −.",
        "Ferramentas (alpha.152)" to "Paleta unificada e layouts adaptáveis nas telas secundárias.",
        "Bateria e energia (alpha.151)" to "Resumo, seletores, filtros e gráficos renovados.",
        "Painéis principais (alpha.150)" to "Controlar com categorias e Monitorado com permissões e serviço organizados.",
        "Navegação (alpha.149)" to "Barra inferior, painel do aparelho e opções de conexão renovados.",
        "Base visual (alpha.148)" to "Paleta compartilhada, cartões, diálogos e temas claro, escuro e AMOLED.",
        "Teste Solar (alpha.147)" to "Registro manual do XL4015, corrente líquida assinada e relatórios CSV.",
        "Busca por funções (alpha.146)" to "A lupa nas páginas principais encontra opções, caminhos e permissões sem executar comandos.",
        "Bateria compacta (alpha.143)" to "O Resumo reúne percentual e previsão num cartão. Testes e Histórico ficam em abas próprias. Cada relatório mostra um gráfico por vez.",
        "Bateria organizada (alpha.141)" to "Leitura atual e resumo separados, corrente com sinal visual de descarga e leitura bruta preservada no diagnóstico.",
        "Notificação compacta (alpha.139)" to "Percentual, temperatura, corrente coerente e previsão no resumo; telemetria remota vinculada à chave.",
        "Segurança de mensagens (alpha.138)" to "Isolamento por host e chave, mDNS TLS estrito e encerramento de espera no servidor.",
        "ADB e sessões (alpha.137)" to "Correção de host opcional na descoberta ADB; avisos e abertura de Mensagens evitam respostas da sessão anterior.",
        "Eventos locais (alpha.136)" to "Consulta autenticada curta enquanto Controlar está visível, alertas por metadados e atualização da central Mensagens; Energia pode acender tela com consentimento local.",
        "Alertas por categoria (alpha.135)" to "Filtros SMS, WhatsApp e outros aplicativos; janela de chegada de até 60 minutos, cursor por pareamento e identificação de atraso.",
        "Interface e sirene (alpha.134)" to "Abre em Controlar, reúne as 12 funcionalidades, oferece sirene, painel Wi-Fi, Energia em grade, notificação enxuta e Sobre completo.",
        "Detalhes e cópia (alpha.133)" to "Detalhes copiáveis, relatório completo e número da linha somente com consentimento local.",
        "Atualizações locais e remotas (alpha.132)" to "Acompanhamento remoto de downloads, cancelamento e retentativa autenticados; instalação continua com autorização local no Android.",
        "Foto remota em um passo (alpha.131)" to "Preparação local da sessão de fotografia e consulta autenticada de prontidão no controlador, sem câmera aberta continuamente.",
        "Bateria local independente (alpha.130)" to "Coleta contínua local opt-in com a tela apagada, sem abrir servidor nem duplicar a rotina quando Monitorado está ativo.",
        "Continuidade e recuperação (alpha.129)" to "Inícios repetidos não recriam agendas; a rede padrão e o registro de continuidade melhoram o diagnóstico.",
        "Conexão estável e WakeLock (alpha.128)" to "Diagnóstico de Doze e locks opcionais de CPU/Wi-Fi, desligados por padrão; liberação ao parar Monitorado.",
        "Preparação remota (alpha.127)" to "Diagnóstico de prontidão local/remota e autorizações individuais; acesso autenticado e permissões locais preservados.",
        "Diagnóstico de alertas (alpha.126)" to "Permissões e canais verificados antes de publicar; registros e notificação de teste em Alertas e proteção.",
        "Notificação local e remota (alpha.125)" to "Percentual, corrente, temperatura, previsão e último contato remoto na notificação do Monitorado, com atualizações limitadas.",
        "Todos os comandos visíveis (alpha.124)" to "Doze comandos sempre disponíveis no Controlar, sem botão de ocultar, com cache visual seguro.",
        "AMOLED e legibilidade (alpha.123)" to "Tema Preto AMOLED, tamanhos de fonte maiores, grades adaptativas e navegação responsiva.",
        "Correção de compilação (alpha.122)" to "Corrigida a altura mínima no histórico de Bateria após o erro do workflow 15.",
        "Configurações compactas (alpha.121)" to "Categorias e permissões reorganizadas, atualizador e diálogos com menos cartões, preservando autorizações locais e instalação por toque.",
        "Bateria compacta (alpha.120)" to "Indicador de percentual, métricas adaptativas e histórico em lista, mantendo diagnósticos e cálculos existentes.",
        "Controlar e Monitorado compactos" to "A alpha.119 trouxe telemetria compacta, painel único de Tela/Câmera/Foto e controles secundários mais densos sem remover confirmações locais.",
        "Design compacto inicial" to "A alpha.118 modernizou Início, navegação, categorias de Ajustes e a organização geral das telas em grades adaptativas.",
        "Estabilidade da conexão" to "Em Controlar ou Configurações, acompanhe latência, tentativas autenticadas, períodos sem medição, falhas e recuperação por aparelho.",
        "Heartbeat e reconexão" to "Nova sonda leve e cifrada, tentativas com espera progressiva e busca apenas em endereços salvos com a mesma chave. Segundo plano pode ser ativado nas configurações.",
        "Correção do build 9" to "A compilação Kotlin passou e 209 dos 210 testes foram aprovados. O teste de versão agora consulta o BuildConfig gerado pelo Gradle, sem exigir o número antigo alpha.112.",
        "Correção do build 8" to "Corrigida a compilação do teste de histórico da bateria. Os recursos de bateria, gráficos, controle remoto e atualizações continuam como antes.",
        "Histórico de bateria com filtros" to "Filtre sessões locais ou do aparelho remoto por tipo (solar, elétrico, consumo, carga/descarga automática) e período de 7, 30, 90 dias ou todo o histórico disponível.",
        "Comparação de testes" to "Compare duas sessões concluídas com taxa em pontos percentuais por hora e cobertura. O app avisa se céu, painel ou condição da tela tornam a comparação inconclusiva.",
        "Gráficos com lacunas" to "Gráficos de percentual, corrente e temperatura mostram eixos, horários e apenas pontos registrados. Intervalos maiores que 90 segundos não recebem linhas inventadas.",
        "Bateria: corrente avançada" to "Corrente instantânea, média Android e média temporal pelo contador, com alerta para sinais contraditórios sem esconder leituras válidas.",
        "Previsão com histórico" to "Previsões de carga/descarga usam tendência recente e histórico comparável quando há dados suficientes; metas de 80%, 90% e 100%.",
        "Sessões e diagnóstico" to "Média líquida da sessão, cobertura de amostras, últimas recargas na tela principal e diagnóstico com valores brutos. Dados remotos continuam autenticados.",
        "Versões diferentes conectam" to "A alpha.112 conversa com a alpha.111 nas operações existentes, usando marcador de protocolo compatível, sem exigir mesmo número do APK.",
        "Atualização mais frequente" to "Padrão de 1 hora, com opções de 30 minutos a 24 horas. O Android poderá atrasar a consulta para economizar energia.",
        "Atualizar aparelho remoto" to "Configurações → Atualizações agora consulta estado remoto e solicita verificação/download no aparelho pareado, após autorização local. Instalação sempre no próprio celular.",
        "Atualizações online" to "Busca novas versões nas Releases do GitHub com o app em segundo plano e opção de baixar o APK automaticamente. Instalar continua exigindo ação local no Android.",
        "Download seguro" to "APK publicado com assinatura estável, hash SHA-256, pacote e versão conferidos antes de aparecer como pronto. Sem novas dependências nem segundo workflow.",
        "Central de permissões" to "Na primeira instalação, confira e solicite os acessos do Android. Também disponível em Configurações, com alertas de pendência no topo.",
        "SMS e acessos especiais" to "SMS requer confirmação separada e pode ser restrito pelo instalador. Acessibilidade e notificações recebidas exigem autorização manual no Android.",
        "Pareamento QR corrigido" to "O protocolo mantém QR uaicelular e porta 37842. Versões 111/112 podem se conectar usando o mesmo protocolo.",
        "GitHub Actions simplificado" to "Um push na branch main inicia um único workflow de APK e Release. Builds anteriores são cancelados quando chega nova alteração.",
        "Agora: Uai Celular" to "Nova identidade e pacote alsistemas.uaicelular. É uma instalação separada: a versão antiga não transfere dados ou chaves automaticamente.",
        "Sessões automáticas" to "Carregamento e descarga são registrados pelo serviço Monitorado, além dos testes manuais Solar, Elétrico, Consumo e Automático.",
        "Previsões conservadoras" to "Autonomia e previsão de carga aparecem somente após variação real suficiente do percentual; dados incertos são identificados.",
        "Alertas local e remoto" to "Meta de carga, bateria baixa e limite de temperatura configuráveis para cada aparelho, com eventos remotos no canal autenticado.",
        "100% confirmado" to "O teste de carga encerra após duas leituras consecutivas de 100%, mesmo se o Android ainda exibir CHARGING."
    )
