# v0.1.0-alpha.228

Tela de localização redesenhada. Pendente: build, teste com GPS real, tema escuro e toques no mapa.

# v0.1.0-alpha.227

Notificações sem seleção e diagnóstico na aba. Pendente: build e teste no Xiaomi monitorado.

# v0.1.0-alpha.226

Mensagens em abas e aviso pendente dispensável. Pendente: build e teste das quatro abas entre dois aparelhos.

# v0.1.0-alpha.225

Painéis inferiores e cartões. Pendente: build e conferência de popups, teclado e tema escuro no aparelho.

# v0.1.0-alpha.224

Notificação, Resumo e Testes renovados. Pendente: build, conferência no aparelho e redesenho das demais telas.

# v0.1.0-alpha.223

Cards de sessão, histórico agrupado e notas atuais. Pendente: build e conferência no aparelho.

# v0.1.0-alpha.222

Busca automática adicionada. Pendente: build, teste em dois aparelhos (aceitar, recusar, expirar, app fechado) e conferência das telas.

# v0.1.0-alpha.221

Aba Monitorado reorganizada. Pendente: build no GitHub Actions e conferência visual.

# v0.1.0-alpha.220

Repositório do atualizador corrigido. Pendente: build, assinatura estável nos Secrets e teste de atualização entre duas versões.

# v0.1.0-alpha.219

Redesenho da tela Controlar e do painel de preparação. Pendente: build no GitHub Actions e conferência visual no aparelho.

# v0.1.0-alpha.218

Base: alpha.217. Corrigida a falha do CI causada por `docs/ARCHITECTURE.md` desatualizado; documentação sincronizada. Pendente: confirmar o build no GitHub Actions e testar no aparelho. Antes de entregar, rodar `python3 tools/check_distribution.py`.

# v0.1.0-alpha.217

Base: alpha.216. Rótulo de exibição fixado explicitamente como `Uai Celular` no `<application>` e na `MainActivity`, mantendo `strings.xml` e `app_identity.json` sincronizados. `applicationId` permanece `alsistemas.uaicelular`; SDK 36, WIRE_COMPAT alpha.111, autenticação, permissões e dados preservados. Build Android e teste em aparelho pendentes.

# v0.1.0-alpha.216

Corrigido o leitor de QR para tolerar BOM/espaços/quebras de linha e aceitar os esquemas anteriores `uairemoto://` e `uai-remoto://` após a renomeação, mantendo validação estrita dos campos, protocolo, IP privado, sessão e chave. Falhas de pareamento agora exibem o detalhe técnico e a versão remota quando confirmada. Testes JVM adicionados. Build Android e teste físico entre dois aparelhos pendentes.

# v0.1.0-alpha.215

Adicionado `app_identity.json` (nome e versão para o GitHub Manager), pasta raiz do ZIP `UaiCelular` e atualizador apontando para `drilemoz/UaiRemoto`. Build Android pendente.

# v0.1.0-alpha.214

Renomeação completa para Uai Celular: pacote `alsistemas.uaicelular`, pastas, textos, documentos, APK `UaiCelular`, manifesto de atualização e esquema de QR. Instalação independente; gere novo QR e use a mesma versão nos dois aparelhos. O repositório GitHub ainda não foi renomeado. Build Android pendente.

# v0.1.0-alpha.213

Workflow de APK com execução manual: GitHub Actions > Gerar APK e Release > Run workflow. O build automático em push na `main` continua. Build Android pendente.

# Continuidade — Uai Celular alpha.212

Base: Uai Celular alpha.211. Nome Uai Celular, applicationId/namespace `alsistemas.uaicelular`, versionCode 212. Pacotes Kotlin e testes movidos para o novo diretório. AL Sistemas Core usa o novo ID de aplicativo; seu namespace independente permanece inalterado.

O repositório existente `drilemoz/Celular-Remoto` e o marcador WIRE_COMPAT/QR não foram alterados. APK e manifesto adotam o nome Uai Celular. Não há migração de dados do pacote anterior; instalar manualmente o primeiro APK e refazer autorizações/pareamento. O atualizador antigo não instala o novo pacote.

Próximos passos: compilar no GitHub Actions, conferir instalação, tela Sobre, permissões, atualização com assinatura estável e funcionamento da bateria. Preservar SDK 36, controles de consentimento e workflow. Ver `docs/VALIDATION_ALPHA212.md`.
