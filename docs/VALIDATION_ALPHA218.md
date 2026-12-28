# Validação alpha.218

Erro do CI (etapa "Conferir versão e distribuição"): `AssertionError: Arquitetura com versionCode desatualizado`.

Causa: a alpha.217 não atualizou `docs/ARCHITECTURE.md`, que continuava em versionCode 216.

Segunda falha (ficaria visível após a primeira): o verificador ainda exigia `@string/app_name`, mas a alpha.217 passou a usar o rótulo literal `Uai Celular`. O verificador foi ajustado; o app não mudou.

- [x] Versão sincronizada em Gradle, AppVersion, `app_identity.json` e documentos.
- [x] `python3 tools/check_distribution.py` executado localmente sem falhas.
- [ ] Testes JVM e build com Gradle/Android SDK 36 no GitHub Actions.
- [ ] Instalação e teste em aparelho.
