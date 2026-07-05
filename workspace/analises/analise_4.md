# Análise do Exercício 4: Service com Repository Mockado

## 📊 Nota Final: 4.5/5.0 - Muito Bom

---

## ✅ O que está correto
- **Uso do Mockito:** A integração com `@ExtendWith(MockitoExtension.class)`, `@Mock` e `@InjectMocks` foi implementada perfeitamente.
- **Estrutura AAA:** O padrão Arrange-Act-Assert foi claramente adotado e organizado com comentários explicativos. Muito limpo!
- **Cenários Cobertos:** Todos os 6 requisitos do exercício foram cobertos com sucesso, testando caminhos felizes e de erro.
- **Melhoria no Verify:** Excelente uso do `never()` ao invés de `times(0)` para garantir que o salvamento não ocorra em fluxos de erro.

## ⚠️ O que pode melhorar (Redundância e Deslizes de Copy-Paste)
Nos testes de erro (`testarErroAoBuscarUsuarioPorUmId` e `testeDeExcluirUmUsuarioQueNaoExisteRetornandoErro`), você cometeu um pequeno deslize conceitual sobre o uso do `assertThrows`:

1. **Execução Duplicada:** No seu `Act`, você chama o `assertThrows` e guarda o resultado na variável `exception`. Mas depois, dentro do `Assert`, no `assertAll`, você chama `assertThrows` **novamente**. Isso faz com que a ação do serviço seja executada duas vezes desnecessariamente no mesmo teste.
2. **Método Incorreto no Segundo Call (Copy-Paste):** No teste de **Excluir Falha**, dentro do seu `assertAll`, o segundo `assertThrows` chama `service.obterPorId(...)` ao invés de `service.excluirUsuario(...)`. Como você já tinha capturado a exceção correta no primeiro `assertThrows`, o teste passou, mas a asserção duplicada testou o método errado.

**Como corrigir de forma elegante:**
Não há necessidade de colocar o `assertThrows` dentro do `assertAll` se você já o chamou e guardou o resultado. O correto é extrair a exceção uma vez e usar o `assertAll` apenas para validar as propriedades dela (como a mensagem).

*Antes:*
```java
IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> service.excluirUsuario(usuarioRetornado.getId()));

assertAll("Garantir que a o metodo chame uma exception e tambem que a mensagem estaja certa",
        () -> assertThrows(IllegalArgumentException.class, () -> service.obterPorId(usuarioRetornado.getId())), // Erro de método e duplicação!
        () -> assertEquals("Não é possível deletar. Usuário inexistente!", exception.getMessage())
);
```

*Depois (Forma Ideal):*
```java
// Act & Assert (Captura a exceção uma única vez)
IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
    () -> service.excluirUsuario(usuarioRetornado.getId())
);

// Assert (Valida apenas o resultado obtido)
assertEquals("Não é possível deletar. Usuário inexistente!", exception.getMessage());
```

---

## 💡 Código Sugerido / Solução Ideal

Aqui está o código completo refatorado, sem redundâncias, com nomes de variáveis ainda mais expressivos e correções nas chamadas duplicadas:

```java
package Exercicio4;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UsuarioServiceTest {

    @Mock
    private UsuarioRepository repository;

    @InjectMocks
    private UsuarioService service;

    // Método utilitário de criação de dados (Object Mother Pattern)
    private Usuario criarUsuarioTeste() {
        return new Usuario(1L, "Joao", "joao123@gmail.com");
    }

    @Test
    public void testasCadastroDeUsuarioComSucesso() {
        // Arrange
        Usuario usuarioParaCadastro = criarUsuarioTeste();
        when(repository.buscarPorEmail(usuarioParaCadastro.getEmail())).thenReturn(Optional.empty());
        when(repository.salvar(any(Usuario.class))).thenReturn(usuarioParaCadastro);

        // Act
        Usuario usuarioRetornado = service.cadastrarUsuario(usuarioParaCadastro);

        // Assert
        assertAll("Retorno das propriedades do Usuario",
                () -> assertEquals(1L, usuarioRetornado.getId()),
                () -> assertEquals("Joao", usuarioRetornado.getNome()),
                () -> assertEquals("joao123@gmail.com", usuarioRetornado.getEmail())
        );
        verify(repository, times(1)).buscarPorEmail(usuarioParaCadastro.getEmail());
        verify(repository, times(1)).salvar(usuarioParaCadastro);
    }

    @Test
    public void testarErroAoCadastrarEmailJaEmUso() {
        // Arrange
        Usuario usuarioDeTeste = criarUsuarioTeste();
        when(repository.buscarPorEmail(usuarioDeTeste.getEmail())).thenReturn(Optional.of(usuarioDeTeste));

        // Act & Assert
        IllegalStateException exception = assertThrows(IllegalStateException.class, 
            () -> service.cadastrarUsuario(usuarioDeTeste)
        );
        
        assertEquals("Email já cadastrado no sistema!", exception.getMessage());
        verify(repository, never()).salvar(any(Usuario.class));
    }

    @Test
    public void testarObterUmusuarioPorID() {
        // Arrange
        Usuario usuarioDeTeste = criarUsuarioTeste();
        when(repository.buscarPorId(usuarioDeTeste.getId())).thenReturn(Optional.of(usuarioDeTeste));

        // Act
        Usuario usuarioRetornado = service.obterPorId(usuarioDeTeste.getId());

        // Assert
        assertAll("O retorno da busca por ID deve retornar o usuario",
                () -> assertEquals(1L, usuarioRetornado.getId()),
                () -> assertEquals("Joao", usuarioRetornado.getNome()),
                () -> assertEquals("joao123@gmail.com", usuarioRetornado.getEmail())
        );
        verify(repository, times(1)).buscarPorId(usuarioDeTeste.getId());
    }

    @Test
    public void testarErroAoBuscarUsuarioPorUmId() {
        // Arrange
        Usuario usuarioDeTeste = criarUsuarioTeste();
        when(repository.buscarPorId(usuarioDeTeste.getId())).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
            () -> service.obterPorId(usuarioDeTeste.getId())
        );

        assertEquals("Usuário não encontrado com o ID: " + usuarioDeTeste.getId(), exception.getMessage());
        verify(repository, times(1)).buscarPorId(usuarioDeTeste.getId());
    }

    @Test
    public void testeDeExcluirUmUsuarioExistente() {
        // Arrange
        Usuario usuarioDeTeste = criarUsuarioTeste();
        when(repository.buscarPorId(usuarioDeTeste.getId())).thenReturn(Optional.of(usuarioDeTeste));

        // Act
        service.excluirUsuario(usuarioDeTeste.getId());

        // Assert
        verify(repository, times(1)).deletarPorId(usuarioDeTeste.getId());
    }

    @Test
    public void testeDeExcluirUmUsuarioQueNaoExisteRetornandoErro() {
        // Arrange
        Usuario usuarioDeTeste = criarUsuarioTeste();
        when(repository.buscarPorId(usuarioDeTeste.getId())).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
            () -> service.excluirUsuario(usuarioDeTeste.getId())
        );

        assertEquals("Não é possível deletar. Usuário inexistente!", exception.getMessage());
        verify(repository, never()).deletarPorId(anyLong());
    }
}
```

---

## 🚀 Próximo Passo
> **Inspetor de Código:** "Parabéns pelo esforço! Você absorveu os conceitos de Mockito muito rápido e aplicou um excelente design de código de teste. Corrija esses pequenos detalhes e envie sua resposta de continuação para o **Mestre dos Testes**."
