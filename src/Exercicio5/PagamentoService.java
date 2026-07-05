package Exercicio5;

import java.math.BigDecimal;

public interface PagamentoService {
    // Retorna true se o pagamento for autorizado
    boolean processar(String clienteEmail, BigDecimal valor);
}
