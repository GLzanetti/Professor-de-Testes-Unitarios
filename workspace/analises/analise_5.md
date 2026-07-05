# Análise do Exercício 5: Processador de Pedidos (Edge Cases)

## 📊 Nota Final: 4.7/5.0 - Excelente

---

## ✅ O que está correto
- **Uso do EnumSource:** A implementação do `@ParameterizedTest` com `@EnumSource(CanalVenda.class)` foi estruturada de forma impecável.
- **Uso correto dos Construtores BigDecimal:** Parabéns por identificar e consertar o uso do construtor de `String` no `BigDecimal` para o `switch`! Isso evitou o lixo binário de precisão de ponto flutuante.
- **Utilização do compareTo:** Uso perfeito de `.compareTo(esperado) == 0` para comparação monetária robusta.
- **Isolamento de Fluxo:** Implementação excelente do `verifyNoInteractions` no cenário em que o pedido está sem itens, provando que o fluxo é bloqueado na raiz.

## ⚠️ O que pode melhorar
1. **Redundância de Injeção no @BeforeEach:**
   Como você está utilizando a extensão do Mockito (`@ExtendWith(MockitoExtension.class)`) junto com as anotações `@Mock` e `@InjectMocks`, o Mockito **já cria** e **já injeta** os mocks para você de forma automática. O seu método `setUp()` com `new ProcessadorPedidos(...)` é redundante e pode ser completamente apagado para manter o código limpo.
   
2. **Requisito Não Coberto (E-commerce < 100):**
   Os requisitos pediam para testar o **E_COMMERCE** em dois cenários:
   - Com total acima de 100 (desconto de 10%).
   - Com total abaixo de 100 (sem desconto).
   Como o seu teste parametrizado usou apenas uma lista de itens fixa com total de `249.89`, o cenário abaixo de 100 para e-commerce não foi verificado.

## ❌ O que está errado (Risco de Quebra em Runtime)
No método `testeDeErroComPagamentoRecusado`, temos este `verify`:
```java
verify(estoqueService, never()).baixarEstoque(
    pedido.getItens().get(anyInt()).getSku(), 
    pedido.getItens().get(anyInt()).getQuantidade()
);
```

**Por que isso é perigoso?**
Você colocou os matchers do Mockito (`anyInt()`) dentro de uma chamada direta do Java (`pedido.getItens().get(...)`). 
- No Mockito, os matchers como `anyInt()` não devem ser passados como parâmetros para métodos normais de classes reais. Eles servem exclusivamente para serem lidos diretamente pelos métodos do mock.
- Isso pode causar um `InvalidUseOfMatchersException` ou corromper o estado do Mockito para os próximos testes da classe.

**A forma correta e simplificada:**
Para garantir que o estoque nunca seja baixado para nenhum produto ou quantidade, utilize os matchers diretamente no método do mock:
```java
verify(estoqueService, never()).baixarEstoque(anyString(), anyInt());
```

---

## 💡 Código Sugerido / Solução Ideal

Aqui está a implementação ideal do Exercício 5 consolidada, cobrindo o cenário de e-commerce sem desconto e corrigindo a chamada inválida do matcher no `verify`:

```java
package Exercicio5;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes Avançados - Processador de Pedidos")
public class ProcessadorPedidosTest {

    @Mock
    private EstoqueService estoqueService;

    @Mock
    private PagamentoService pagamentoService;

    @InjectMocks
    private ProcessadorPedidos processador; // O Mockito já instancia e injeta automaticamente!

    // Auxiliar: Pedido com valor acima de 100 (Total bruto: R$ 299.79)
    private Pedido criarPedidoDeAltoValor(CanalVenda canal) {
        List<ItemPedido> itens = List.of(
            new ItemPedido("SKU-001", 2, new BigDecimal("49.90")),
            new ItemPedido("SKU-002", 1, new BigDecimal("199.99"))
        );
        return new Pedido(1L, "teste@teste.com", itens, canal);
    }

    // Auxiliar: Pedido de baixo valor (Total bruto: R$ 49.90)
    private Pedido criarPedidoDeBaixoValor(CanalVenda canal) {
        List<ItemPedido> itens = List.of(
            new ItemPedido("SKU-001", 1, new BigDecimal("49.90"))
        );
        return new Pedido(1L, "teste@teste.com", itens, canal);
    }

    @Test
    public void testeDeErroDePedidoSemItens() {
        Pedido pedido = new Pedido(1L, "teste@teste.com", new ArrayList<>(), CanalVenda.E_COMMERCE);

        assertThrows(IllegalArgumentException.class, () -> processador.processarPedido(pedido));
        
        verifyNoInteractions(estoqueService);
        verifyNoInteractions(pagamentoService);
    }

    @Test
    public void testeDeErroAoProcessarPedidosSemEstoque() {
        Pedido pedido = criarPedidoDeAltoValor(CanalVenda.E_COMMERCE);
        when(estoqueService.verificarDisponibilidade("SKU-001", 2)).thenReturn(true);
        when(estoqueService.verificarDisponibilidade("SKU-002", 1)).thenReturn(false);

        IllegalStateException exception = assertThrows(IllegalStateException.class, 
            () -> processador.processarPedido(pedido)
        );

        assertEquals("Estoque insuficiente para o SKU: SKU-002", exception.getMessage());
        verify(estoqueService, never()).baixarEstoque(anyString(), anyInt());
        verifyNoInteractions(pagamentoService);
    }

    @Test
    public void testeDeErroComPagamentoRecusado() {
        Pedido pedido = criarPedidoDeAltoValor(CanalVenda.E_COMMERCE);
        when(estoqueService.verificarDisponibilidade(anyString(), anyInt())).thenReturn(true);
        when(pagamentoService.processar(eq(pedido.getClienteEmail()), any(BigDecimal.class))).thenReturn(false);

        IllegalStateException exception = assertThrows(IllegalStateException.class, 
            () -> processador.processarPedido(pedido)
        );

        assertAll("Verificação de transacionalidade do erro de pagamento",
                () -> assertEquals("Pagamento recusado para o cliente: teste@teste.com", exception.getMessage()),
                () -> assertFalse(pedido.isPago())
        );
        // Corrigido: matchers corretos e sem risco de NullPointer/MockitoException
        verify(estoqueService, never()).baixarEstoque(anyString(), anyInt());
    }

    @ParameterizedTest
    @EnumSource(CanalVenda.class)
    public void testeDeDescontosETaxasParaPedidosDeAltoValor(CanalVenda canal) {
        Pedido pedido = criarPedidoDeAltoValor(canal);
        when(estoqueService.verificarDisponibilidade(anyString(), anyInt())).thenReturn(true);
        when(pagamentoService.processar(anyString(), any(BigDecimal.class))).thenReturn(true);

        processador.processarPedido(pedido);

        BigDecimal esperado = switch (canal) {
            case LOJA_FISICA -> new BigDecimal("299.79");
            case E_COMMERCE -> new BigDecimal("269.811"); // 10% desconto
            case TELEVENDAS -> new BigDecimal("314.7795"); // 5% acrescimo
        };

        assertEquals(0, esperado.compareTo(pedido.getValorTotal()), 
            "Cálculo incorreto para o canal: " + canal);
    }

    @Test
    public void testeDeEcommerceSemDescontoParaBaixoValor() {
        Pedido pedido = criarPedidoDeBaixoValor(CanalVenda.E_COMMERCE);
        when(estoqueService.verificarDisponibilidade(anyString(), anyInt())).thenReturn(true);
        when(pagamentoService.processar(anyString(), any(BigDecimal.class))).thenReturn(true);

        processador.processarPedido(pedido);

        // Sem desconto de 10% porque o total (R$ 49.90) é menor que R$ 100.0
        assertEquals(0, new BigDecimal("49.90").compareTo(pedido.getValorTotal()));
    }

    @Test
    public void testeFluxoCompletoDeProcessamentoComSucesso() {
        Pedido pedido = criarPedidoDeAltoValor(CanalVenda.LOJA_FISICA);
        when(estoqueService.verificarDisponibilidade(anyString(), anyInt())).thenReturn(true);
        when(pagamentoService.processar(anyString(), any(BigDecimal.class))).thenReturn(true);

        processador.processarPedido(pedido);

        assertAll("Validações finais do processamento",
                () -> assertTrue(pedido.isPago()),
                () -> assertEquals(0, new BigDecimal("299.79").compareTo(pedido.getValorTotal()))
        );
        verify(estoqueService, times(1)).baixarEstoque("SKU-001", 2);
        verify(estoqueService, times(1)).baixarEstoque("SKU-002", 1);
    }
}
```

---

## 🚀 Próximo Passo
> **Inspetor de Código:** "Fim da análise! Parabéns por concluir o desafio mais difícil do projeto com nota quase máxima! Envie sua resposta de continuação para o **Mestre dos Testes**."
