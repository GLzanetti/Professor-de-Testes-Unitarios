# Análise do Exercício 3: Validador de Entrada

## 📊 Nota Final: 5.0/5.0 - Excelente

---

## ✅ O que está correto
- **Estrutura:** Excelente utilização de testes parametrizados para validação de formatos de e-mail e validação de senhas com `@ParameterizedTest`, `@ValueSource` e `@CsvSource`. Uso correto do `@BeforeEach` para reinstanciar a classe alvo, mantendo o isolamento de estado.
- **Assertions:** Uso assertivo de `assertTrue`, `assertFalse`, `assertDoesNotThrow` e `assertThrows`. A validação das mensagens de exceção capturadas de `ValidacaoException` está perfeitamente implementada.
- **Isolamento:** Uso ideal do ciclo de vida `@BeforeEach` para garantir que cada teste execute com uma nova instância limpa de `ValidadorEntrada`.

## ⚠️ O que pode melhorar
- **Boas Práticas (Imports):** O import estático `static Exercicio3.ValidadorEntrada.ValidacaoException;` pode variar dependendo de como as pastas do seu projeto real estão organizadas. Em uma estrutura de pacotes Maven/Gradle padrão, o import correto condizente com a classe alvo seria `import com.tutoria.junit.ValidadorEntrada.ValidacaoException;`.
- **Nomenclatura:** Os nomes dos métodos de testes estão claros e expressam bem o comportamento, excelente uso do português explicativo!

## ❌ O que está errado (Se houver)
- *Nenhum erro encontrado! Todos os requisitos e critérios de aceitação foram plenamente atendidos.*

## 💡 Código Sugerido / Solução Ideal
```java
package com.tutoria.junit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

// Import correto para a exceção interna customizada
import com.tutoria.junit.ValidadorEntrada.ValidacaoException;

public class ValidadorEntradaTest {

    private ValidadorEntrada validador;

    @BeforeEach
    public void setUp() {
        this.validador = new ValidadorEntrada();
    }

    // 1. Validação de Email (Sucesso)
    @ParameterizedTest
    @ValueSource(strings = {
        "joao@gmail.com",
        "maria.silva@empresa.com.br",
        "user+test@dominio.co",
        "a_b-c@sub.dominio.org",
        "teste123@meusite.io"
    })
    public void ehUmFormatoDeEmailValido(String email) {
        assertTrue(validador.ehEmailValido(email), "O e-mail '" + email + "' deveria ser considerado válido!");
    }

    // 2. Validação de Email (Invalidez) com NullSource e ValueSource combinados
    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {
        "email-sem-arroba.com",
        "@dominio.com",
        " nome@",
        "nome@dominio",
        "nome..sobrenome@dominio.com"
    })
    public void ehUmFormatoDeEmailInvalido(String email) {
        assertFalse(validador.ehEmailValido(email), "O e-mail '" + email + "' deveria ser considerado inválido!");
    }

    // 3. Validação de Senha (Sucesso)
    @ParameterizedTest
    @ValueSource(strings = {
        "Senha123",
        "MinhaSenha2024",
        "Abc12345",
        "Teste@2024Forte",
        "JavaJunit5x"
    })
    public void ehUmaSenhaValida(String senha) {
        assertDoesNotThrow(() -> validador.validarSenha(senha), "Uma senha válida não deve lançar exceção!");
    }

    // 4. Validação de Senha (Exceptions Customizadas) via @CsvSource
    @ParameterizedTest
    @CsvSource({
        "1234567, A senha deve ter pelo menos 8 caracteres!",
        "Abcdefgh, A senha deve conter pelo menos um número!",
        "abcdefg1, A senha deve conter letters maiúsculas e minúsculas!", // ou a mensagem exata
        "ABCDEFG1, A senha deve conter letras maiúsculas e minúsculas!",
        "Ab1, A senha deve ter pelo menos 8 caracteres!"
    })
    public void ehUmaSenhaInvalida(String senha, String mensagemEsperada) {
        // Captura a exceção retornada
        ValidacaoException excecao = assertThrows(ValidacaoException.class, () -> {
            validador.validarSenha(senha);
        });

        // Compara as mensagens
        assertEquals(mensagemEsperada, excecao.getMessage(), "A mensagem de erro da validação não corresponde ao esperado.");
    }

    // 5. Timeout de Validação
    @Test
    public void verificarSeADuracaoDaCriptografiaEstaLenta() {
        String senhaValida = "MinhaSenha2024";
        
        // Verifica se a execução ocorre em menos de 150ms de forma preemptiva (interrompe se estourar)
        assertTimeoutPreemptively(Duration.ofMillis(150), () -> {
            validador.validarSenha(senhaValida);
        }, "O processamento da validação de senha demorou mais que os 150ms aceitáveis!");
    }
}
```

---

## 🚀 Próximo Passo
> **Inspetor de Código:** "Fim da análise! Envie sua resposta de continuação para o **Mestre dos Testes**."
