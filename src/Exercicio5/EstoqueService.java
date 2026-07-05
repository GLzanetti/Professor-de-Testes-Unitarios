package Exercicio5;

import java.math.BigDecimal;

public interface EstoqueService {
    boolean verificarDisponibilidade(String sku, int quantidade);
    void baixarEstoque(String sku, int quantidade);
}


