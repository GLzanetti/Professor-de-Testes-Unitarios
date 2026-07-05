package Exercicio5;

import java.math.BigDecimal;

public class ProcessadorPedidos {

    private final EstoqueService estoqueService;
    private final PagamentoService pagamentoService;

    public ProcessadorPedidos(EstoqueService estoqueService, PagamentoService pagamentoService) {
        this.estoqueService = estoqueService;
        this.pagamentoService = pagamentoService;
    }

    public void processarPedido(Pedido pedido) {
        if (pedido.getItens() == null || pedido.getItens().isEmpty()) {
            throw new IllegalArgumentException("Pedido não possui itens!");
        }

        // 1. Validar disponibilidade de estoque para todos os itens
        for (ItemPedido item : pedido.getItens()) {
            if (!estoqueService.verificarDisponibilidade(item.getSku(), item.getQuantidade())) {
                throw new IllegalStateException("Estoque insuficiente para o SKU: " + item.getSku());
            }
        }

        // 2. Calcular valor total do pedido com regras de frete/desconto por canal
        BigDecimal total = BigDecimal.ZERO;
        for (ItemPedido item : pedido.getItens()) {
            BigDecimal subtotal = item.getPrecoUnitario().multiply(BigDecimal.valueOf(item.getQuantidade()));
            total = total.add(subtotal);
        }

        // Aplicar taxa de conveniência/desconto de acordo com o canal
        if (pedido.getCanal() == CanalVenda.TELEVENDAS) {
            // Acréscimo de 5% de taxa de serviço
            total = total.multiply(BigDecimal.valueOf(1.05));
        } else if (pedido.getCanal() == CanalVenda.E_COMMERCE && total.compareTo(BigDecimal.valueOf(100.0)) > 0) {
            // Desconto de 10% para compras acima de R$100 no e-commerce
            total = total.multiply(BigDecimal.valueOf(0.90));
        }

        pedido.setValorTotal(total);

        // 3. Processar Pagamento
        boolean pagoComSucesso = pagamentoService.processar(pedido.getClienteEmail(), total);
        if (!pagoComSucesso) {
            throw new IllegalStateException("Pagamento recusado para o cliente: " + pedido.getClienteEmail());
        }

        pedido.setPago(true);

        // 4. Confirmar a baixa no estoque
        for (ItemPedido item : pedido.getItens()) {
            estoqueService.baixarEstoque(item.getSku(), item.getQuantidade());
        }
    }
}
