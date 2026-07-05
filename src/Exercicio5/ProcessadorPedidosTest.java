package Exercicio5;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ProcessadorPedidosTest {

    @Mock
    private EstoqueService estoqueService;

    @Mock
    private PagamentoService pagamentoService;

    @InjectMocks
    private ProcessadorPedidos processador;

    private Pedido criarPedido(){
        List<ItemPedido> itemPedidos = new ArrayList<>();
        itemPedidos.add(new ItemPedido("SKU-001", 2, new BigDecimal("49.90")));
        itemPedidos.add(new ItemPedido("SKU-002", 1, new BigDecimal("199.99")));

        return new Pedido(1L, "teste@teste.com", itemPedidos, CanalVenda.E_COMMERCE);
    }

    private Pedido criarPedidoSemItens(){
        List<ItemPedido> itemPedidos = new ArrayList<>();
        return new Pedido(1L, "teste@teste.com", itemPedidos, CanalVenda.E_COMMERCE);
    }

    @BeforeEach
    public void setUp(){
        processador = new ProcessadorPedidos(estoqueService, pagamentoService);
    }

    @Test
    public void testeDeErroDePedididoSemItens(){
        //Arrange
        Pedido pedido = criarPedidoSemItens();

        //Act

        //Assert
        assertThrows(IllegalArgumentException.class, () -> processador.processarPedido(pedido));
        verifyNoInteractions(estoqueService);
        verifyNoInteractions(pagamentoService);
    }

    @Test
    public void testeDeErroAoProcessarPedidosSemItensNoEstoque(){
        //Arrange
        Pedido pedido = criarPedido();
        when(estoqueService.verificarDisponibilidade(pedido.getItens().get(0).getSku(), pedido.getItens().get(0).getQuantidade())).thenReturn(true);
        when(estoqueService.verificarDisponibilidade(pedido.getItens().get(1).getSku(), pedido.getItens().get(1).getQuantidade())).thenReturn(false);

        //Act
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> processador.processarPedido(pedido));

        //Assert
        assertAll("O teste deve retornar a menssagem de erro correta",
                () -> assertEquals("Estoque insuficiente para o SKU: " + pedido.getItens().get(1).getSku(), exception.getMessage())
                );
        verify(estoqueService, never()).baixarEstoque(pedido.getItens().get(0).getSku(), pedido.getItens().get(0).getQuantidade());
        verify(estoqueService, never()).baixarEstoque(pedido.getItens().get(1).getSku(), pedido.getItens().get(1).getQuantidade());
        verifyNoInteractions(pagamentoService);
    }

    @Test
    public void testeDeErroComPagamentoRecusado(){
        //Arrange
        Pedido pedido = criarPedido();
        when(estoqueService.verificarDisponibilidade(pedido.getItens().get(0).getSku(), pedido.getItens().get(0).getQuantidade())).thenReturn(true);
        when(estoqueService.verificarDisponibilidade(pedido.getItens().get(1).getSku(), pedido.getItens().get(1).getQuantidade())).thenReturn(true);
        when(pagamentoService.processar(eq(pedido.getClienteEmail()), any(BigDecimal.class))).thenReturn(false);

        //Act
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> processador.processarPedido(pedido));

        //Asset
        assertAll("O teste deve verificar se o erro lancado sera de pagamento recusado, se o pedido nao foi pago e se o estoque nao foi mexiddo",
                () -> assertEquals("Pagamento recusado para o cliente: " + pedido.getClienteEmail(), exception.getMessage()),
                () -> assertFalse(pedido.isPago())
        );
        verify(estoqueService, never()).baixarEstoque(pedido.getItens().get(anyInt()).getSku(), pedido.getItens().get(anyInt()).getQuantidade());
    }

    @ParameterizedTest
    @EnumSource(CanalVenda.class)
    public void testeDeDescontosAplicadosPorCanaisDiferentes(CanalVenda canalVenda){

        //Arrange
        List<ItemPedido> itemPedidos = new ArrayList<>();
        itemPedidos.add(new ItemPedido("SKU-001", 1, new BigDecimal("49.90")));
        itemPedidos.add(new ItemPedido("SKU-002", 1, new BigDecimal("199.99")));
        Pedido pedido = new Pedido(1L, "teste@teste.com", itemPedidos, canalVenda);
        when(estoqueService.verificarDisponibilidade(anyString(), anyInt())).thenReturn(true);
        when(pagamentoService.processar(anyString(), any(BigDecimal.class))).thenReturn(true);

        //Act
        processador.processarPedido(pedido);

        //Assert
        BigDecimal esperado = switch(canalVenda){
            case LOJA_FISICA -> new BigDecimal("249.89");
            case E_COMMERCE -> new BigDecimal("224.901");
            case TELEVENDAS -> new BigDecimal("262.3845");
        };
//
        assertEquals(0, esperado.compareTo(pedido.getValorTotal()), "O teste deve retornar o valor total correto com base no canal de vendas");
    }

    @Test
    public void testeParaVerificarOfluxoCompletoDeProcessamentoDePedido(){
        //Arrange
        Pedido pedido = criarPedido();
        BigDecimal esperado = new BigDecimal("269.811");
        when(estoqueService.verificarDisponibilidade(anyString(), anyInt())).thenReturn(true);
        when(pagamentoService.processar(anyString(), any(BigDecimal.class))).thenReturn(true);

        //Act
        processador.processarPedido(pedido);

        //Assert
        assertAll("O teste deve passar tudo corretamente",
                () -> assertTrue(pedido.isPago()),
                () -> assertEquals(0, esperado.compareTo(pedido.getValorTotal()))
                );
        verify(estoqueService).baixarEstoque(pedido.getItens().get(0).getSku(), pedido.getItens().get(0).getQuantidade());
        verify(estoqueService).baixarEstoque(pedido.getItens().get(1).getSku(), pedido.getItens().get(1).getQuantidade());

    }
}


//- [ X ] **Erro de Itens Vazios:** Fornecer um pedido sem itens e garantir que lança `IllegalArgumentException`. Nenhum serviço mockado deve ser invocado nesse cenário.
//- [ X ] **Erro de Estoque Insuficiente:** Criar um pedido com 2 itens. Mockar o estoque para retornar `true` para o primeiro SKU e `false` para o segundo SKU. Verificar se o sistema lança `IllegalStateException` com a mensagem certa contendo o SKU sem estoque. Verificar que o `PagamentoService` **nunca** foi chamado e que **nenhum** item teve estoque baixado.
//- [ X ] **Erro de Pagamento Recusado:** Mockar estoque como disponível para todos os itens. Mockar pagamento como recusado (retornando `false`). Verificar se lança `IllegalStateException` de pagamento recusado, se o pedido continua marcado como **não pago** e se o estoque **não** foi baixado (integridade de fluxo).
//- [ X ] **Descontos e Taxas por Canal (Parametrizado):** Criar um teste parametrizado usando `@EnumSource` ou `@MethodSource` para testar o cálculo correto do valor total do pedido baseado no canal. Validar os seguintes sub-cenários (use `assertAll` para agrupar as verificações):
//  - **E_COMMERCE** com total acima de 100 deve aplicar 10% de desconto.
//  - **E_COMMERCE** com total abaixo de 100 não deve aplicar desconto.
//  - **TELEVENDAS** deve acrescer 5% de taxa, independente do valor total.
//  - **LOJA_FISICA** deve manter o valor total exato dos itens.
//- [ X ] **Sucesso de Processamento Completo:** Mockar todos os fluxos com sucesso. Chamar o serviço e validar no final se:
//  - O pedido foi modificado para pago (`isPago() == true`).
//  - O valor total foi calculado corretamente.
//  - O método `baixarEstoque` foi chamado exatamente com os parâmetros corretos para cada item do pedido.