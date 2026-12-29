# Validação alpha.220

- Atualizações automáticas: o app consultava `drilemoz/UaiRemoto`, mas as Releases saem de `drilemoz/UaiCelular`.
- A conferência do CI agora falha se o atualizador apontar para outro repositório.

- [x] `python3 tools/check_distribution.py` sem falhas.
- [ ] Testes JVM e build no GitHub Actions.
- [ ] Release com `uai-celular-update.json` (exige os quatro Secrets de assinatura).
- [ ] Atualização real de uma versão para a seguinte.
