# Relatório de Análise Técnica: Exercício 1 - Calculadora

**Data:** 2026-06-20
**Aluno:** Gabriel Lima Zanetti
**Nota:** 4.5 / 5.0

## 🎯 Avaliação Técnica
- **Padrão AAA:** Implementado corretamente com clara separação entre Arrange, Act e Assert.
- **Nomeação:** Métodos altamente descritivos e claros.
- **Assertions:** Uso adequado de assertEquals e assertThrows.
- **Observações:** O código está limpo e atende a todos os requisitos. Como ponto de melhoria, recomenda-se o uso de `@BeforeEach` para instanciar a classe alvo em vez de um atributo de classe, garantindo isolamento total.

## 💡 Solução Ideal Comentada
```java
package com.tutoria.junit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Testes para a classe Calculadora")
public class CalculadoraTest {

    private Calculadora calc;

    @BeforeEach
    void setUp() {
        calc = new Calculadora();
    }

    @Test
    @DisplayName("Deve somar dois números corretamente")
    void testarSomaDeDoisNumerosInteiros(){
        // Arrange
        int esperado = 4;

        // Act
        int resultado = calc.somar(2, 2);

        // Assert
        assertEquals(esperado, resultado, "O resultado esperado de 2+2 é 4");
    }

    @Test
    @DisplayName("Deve subtrair dois números corretamente")
    void testarSubtracaoDeDoisNumeros(){
        // Arrange
        int esperado = 10;

        // Act
        int resultado = calc.subtrair(20, 10);

        // Assert
        assertEquals(esperado, resultado, "O resultado esperado de 20-10 é 10");
    }

    @Test
    @DisplayName("Deve retornar zero ao multiplicar por zero")
    void testarMultiplicacaoComZero(){
        // Arrange
        int esperado = 0;

        // Act
        int resultado = calc.multiplicar(5, 0);

        // Assert
        assertEquals(esperado, resultado, "O resultado esperado de 5*0 é 0");
    }

    @Test
    @DisplayName("Deve lançar exceção ao dividir por zero")
    void testarDivisaoPorZeroLancaArithmeticException() {
        // Assert & Act
        assertThrows(ArithmeticException.class , () -> calc.dividir(10, 0), "Deveria lançar ArithmeticException");
    }
}
```
