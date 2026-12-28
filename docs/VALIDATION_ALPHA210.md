# Validação planejada — alpha.210

Escopo desta versão:
- foco de digitação nos pop-ups `Iniciar Solar` e `Leitura solar manual`;
- chips rápidos de potência nominal;
- sessão ativa com ações em linha;
- relatório resumido com corrente mínima/máxima/média e temperatura;
- gráficos recolhidos por padrão.

Testes executados neste ambiente:
- verificação estrutural por `tools/check_distribution.py`;
- inspeção manual das referências de UI e do código alterado.

Testes pendentes em Android real/CI:
- tocar nos campos e confirmar abertura do teclado;
- registrar leitura do XL4015 e salvar;
- iniciar/finalizar teste solar;
- conferir botões em linha em 320/360/393 dp;
- abrir relatório, expandir gráficos e compartilhar/salvar CSV.
