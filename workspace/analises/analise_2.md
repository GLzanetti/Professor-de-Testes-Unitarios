# Análise do Exercício 2: Gerenciador de Tarefas

## Nota: 4.8/5

## ✅ O que está certo
- **Isolamento de Estado:** O uso do `@BeforeEach` está perfeito, garantindo uma nova instância de `GerenciadorTarefas` a cada teste.
- **Estrutura:** Seguiu corretamente a organização lógica e os requisitos propostos.
- **Uso de Asserções:** Empregou de forma muito inteligente o `assertAll` em cenários distintos (validação de exceções e busca), demonstrando domínio do conceito.
- **Lógica de Teste:** Todos os cenários de sucesso e falha (adicionar, remover, exceções) foram cobertos corretamente.

## ⚠️ O que pode melhorar
- **Nomenclatura:** Embora claros, os nomes dos métodos podem ser ainda mais expressivos. Por exemplo, `verificarRemocaoDeTarefas` poderia ser `deveRemoverTarefaExistenteComSucesso`, seguindo um padrão que já descreve o comportamento esperado e o resultado (estilo BDD).
- **Importações:** Lembre-se de sempre conferir se os imports estão completos. Em um ambiente real, faltou o `package com.tutoria.junit;` e o import do `java.util.Optional` (embora o compilador possa ter resolvido, é boa prática ser explícito).

## ❌ O que está errado
- Nenhum erro de lógica encontrado. O código está excelente e atende a todos os critérios de aceitação.

## 💡 Dicas para próximo nível
- **JUnit 5 DisplayName:** Tente utilizar a anotação `@DisplayName` em seus testes. Isso torna os relatórios de execução muito mais legíveis para outros desenvolvedores.
- **Mockito:** No próximo exercício, entraremos no território dos Mocks. Estude um pouco sobre como simular dependências externas, pois será a chave para o exercício 4!

---
*Análise registrada com sucesso em `workspace/analises/analise_2.md`.*
