package Exercicio5;

import java.math.BigDecimal;
import java.util.List;

public class Pedido {

    private Long id;
    private String clienteEmail;
    private List<ItemPedido> itens;
    private CanalVenda canal;
    private BigDecimal valorTotal;
    private boolean pago;

    public Pedido(Long id, String clienteEmail, List<ItemPedido> itens, CanalVenda canal) {
        this.id = id;
        this.clienteEmail = clienteEmail;
        this.itens = itens;
        this.canal = canal;
        this.pago = false;
    }

    public Long getId() { return id; }
    public String getClienteEmail() { return clienteEmail; }
    public List<ItemPedido> getItens() { return itens; }
    public CanalVenda getCanal() { return canal; }
    public BigDecimal getValorTotal() { return valorTotal; }
    public void setValorTotal(BigDecimal valorTotal) { this.valorTotal = valorTotal; }
    public boolean isPago() { return pago; }
    public void setPago(boolean pago) { this.pago = pago; }
}
