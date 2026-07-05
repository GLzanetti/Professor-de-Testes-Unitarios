package Exercicio5;

import java.math.BigDecimal;


public class ItemPedido {

    private String sku;
    private int quantidade;
    private BigDecimal precoUnitario;

    public ItemPedido(String sku, int quantidade, BigDecimal precoUnitario) {
        this.sku = sku;
        this.quantidade = quantidade;
        this.precoUnitario = precoUnitario;
    }

    public String getSku() { return sku; }
    public int getQuantidade() { return quantidade; }
    public BigDecimal getPrecoUnitario() { return precoUnitario; }
}


