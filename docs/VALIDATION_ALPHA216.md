# Validação alpha.216

Base: alpha.215.

- [x] Leitura QR remove BOM e espaços externos antes do parse.
- [x] Compatibilidade de esquema com `uaicelular`, `uairemoto` e `uai-remoto`; demais esquemas continuam rejeitados.
- [x] Validação de versão do protocolo, porta, IP privado, campos, sessão e chave preservada.
- [x] Falha no pareamento apresenta explicação, verificações e detalhe técnico; versão remota somente quando confirmada.
- [x] `versionName`, `versionCode`, `AppVersion.NAME` e `app_identity.json` sincronizados.
- [ ] Executar `gradle :app:testDebugUnitTest :app:assembleDebug --stacktrace` no ambiente Android SDK 36.
- [ ] Testar QR entre dois aparelhos físicos, incluindo QR gerado pela versão anterior.
