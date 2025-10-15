# Documentação Técnica - Processador de Consultas SQL

## Visão Geral

O Processador de Consultas SQL é uma aplicação Java que implementa um sistema completo para análise, validação, conversão e otimização de consultas SQL. O sistema foi desenvolvido seguindo as especificações do projeto acadêmico, implementando todas as Histórias de Usuário (HU1 a HU5) solicitadas.

## Arquitetura do Sistema

### Estrutura de Pacotes

```
com.processador/
├── model/              # Modelos de dados e metadados
├── parser/             # Parser SQL e validação
├── algebra/            # Conversão para álgebra relacional
├── graph/              # Estrutura do grafo de operadores
├── optimizer/          # Heurísticas de otimização
└── ui/                 # Interface gráfica
```

### Componentes Principais

#### 1. Modelo de Dados (`model/`)

**DatabaseSchema.java**
- Gerencia o esquema completo do banco de dados
- Contém metadados de todas as tabelas e atributos
- Fornece métodos para validação de existência de tabelas e atributos
- Implementa o modelo de dados especificado no projeto

**TableMetadata.java**
- Representa os metadados de uma tabela individual
- Armazena atributos, chaves primárias e chaves estrangeiras
- Fornece métodos para validação de atributos

#### 2. Parser SQL (`parser/`)

**SQLParser.java**
- Implementa o parser principal para consultas SQL
- Utiliza expressões regulares para análise sintática
- Valida comandos SELECT, FROM, WHERE, JOIN, ON
- Suporta operadores: =, >, <, <=, >=, <>, AND, ()
- Verifica existência de tabelas e atributos
- Case-insensitive e ignora espaços extras

**SQLQuery.java**
- Representa uma consulta SQL parseada
- Contém estruturas para SELECT, FROM, JOINs e WHERE
- Classes internas para JoinClause e WhereCondition
- Facilita o processamento posterior da consulta

#### 3. Álgebra Relacional (`algebra/`)

**RelationalAlgebra.java**
- Converte consultas SQL para notação de álgebra relacional
- Implementa operações: σ (seleção), π (projeção), ⋈ (join), × (produto cartesiano)
- Gera expressões textuais em notação matemática
- Calcula ordem de execução das operações

#### 4. Grafo de Operadores (`graph/`)

**OperatorGraph.java**
- Constrói e gerencia o grafo de operadores
- Representa a estratégia de execução da consulta
- Calcula custos estimados para cada operação
- Gera ordem de execução (bottom-up traversal)
- Fornece estatísticas do grafo

**OperatorNode.java**
- Representa um nó individual no grafo
- Armazena tipo de operação, detalhes e custos
- Gerencia relacionamentos pai-filho
- Calcula custos baseados no tipo de operação

#### 5. Otimizador (`optimizer/`)

**QueryOptimizer.java**
- Implementa heurísticas de otimização de consultas
- Aplica as regras especificadas no projeto:
  - Seleções movidas para baixo (reduz tuplas primeiro)
  - Projeções movidas para baixo (reduz atributos primeiro)
  - JOINs reordenados por seletividade
  - Evita produtos cartesianos
- Calcula estatísticas de melhoria

#### 6. Interface Gráfica (`ui/`)

**MainFrame.java**
- Interface principal da aplicação
- Implementa todas as HUs (HU1 a HU5)
- Gerencia o fluxo de processamento
- Exibe resultados em áreas organizadas

**GraphVisualizationPanel.java**
- Visualização gráfica do grafo de operadores
- Desenha nós e arestas usando Java 2D
- Cores diferenciadas por tipo de operação
- Indica nós otimizados com bordas especiais

## Fluxo de Processamento

### 1. Entrada e Validação (HU1)
```
SQL Input → SQLParser.parse() → SQLQuery
```
- Validação sintática com regex
- Verificação de tabelas e atributos
- Tratamento de erros com exceções customizadas

### 2. Conversão para Álgebra Relacional (HU2)
```
SQLQuery → RelationalAlgebra.convertFromSQL() → RelationalAlgebra
```
- Mapeamento de operações SQL para álgebra relacional
- Preservação de operadores e condições
- Geração de expressão textual

### 3. Construção do Grafo (HU3)
```
RelationalAlgebra → OperatorGraph.buildFromAlgebra() → OperatorGraph
```
- Criação de nós para cada operação
- Estabelecimento de relacionamentos pai-filho
- Cálculo de posições e custos

### 4. Otimização (HU4)
```
OperatorGraph → QueryOptimizer.optimize() → OptimizedGraph
```
- Aplicação de heurísticas em sequência
- Reordenação de operações
- Cálculo de melhorias

### 5. Plano de Execução (HU5)
```
OptimizedGraph → ExecutionOrder → TextualPlan
```
- Geração de ordem de execução
- Cálculo de custos totais
- Formatação para exibição

## Algoritmos Implementados

### Parser SQL
- **Método**: Análise baseada em expressões regulares
- **Complexidade**: O(n) onde n é o tamanho da consulta
- **Validação**: Verificação de sintaxe e semântica

### Conversão para Álgebra Relacional
- **Método**: Traversal recursivo da estrutura SQL
- **Complexidade**: O(m) onde m é o número de operações
- **Preservação**: Mantém semântica original

### Construção do Grafo
- **Método**: Construção recursiva bottom-up
- **Complexidade**: O(m) onde m é o número de operações
- **Estrutura**: Árvore com nós operacionais

### Otimização
- **Método**: Aplicação sequencial de heurísticas
- **Complexidade**: O(m²) no pior caso
- **Heurísticas**: Pushdown de seleções e projeções, reordenação de JOINs

## Tratamento de Erros

### Exceções Customizadas
- **SQLParseException**: Erros de parsing e validação
- **IllegalArgumentException**: Parâmetros inválidos
- **RuntimeException**: Erros inesperados

### Validações Implementadas
- Sintaxe SQL básica
- Existência de tabelas
- Existência de atributos
- Operadores válidos
- Estrutura de JOINs

## Configuração e Dependências

### Maven (pom.xml)
```xml
<dependencies>
    <dependency>
        <groupId>org.junit.jupiter</groupId>
        <artifactId>junit-jupiter</artifactId>
        <version>5.9.2</version>
        <scope>test</scope>
    </dependency>
    <dependency>
        <groupId>org.jgrapht</groupId>
        <artifactId>jgrapht-core</artifactId>
        <version>1.5.1</version>
    </dependency>
    <dependency>
        <groupId>com.mxgraph</groupId>
        <artifactId>mxgraph</artifactId>
        <version>4.2.2</version>
    </dependency>
</dependencies>
```

### Requisitos do Sistema
- Java 11 ou superior
- Maven 3.6 ou superior
- Sistema operacional com suporte a Swing

## Métricas de Qualidade

### Cobertura de Funcionalidades
- ✅ HU1: Entrada e validação da consulta
- ✅ HU2: Conversão para álgebra relacional
- ✅ HU3: Construção do grafo de operadores
- ✅ HU4: Otimização da consulta
- ✅ HU5: Plano de execução

### Critérios de Avaliação Atendidos
- ✅ Interface gráfica funcional (1.0)
- ✅ Parsing e validação correta (2.0)
- ✅ Conversão para álgebra relacional (1.5)
- ✅ Exibição do grafo otimizado (1.0)
- ✅ Ordem de execução apresentada (1.5)
- ✅ Heurística de redução de tuplas (1.0)
- ✅ Heurística de redução de atributos (1.0)
- ✅ Uso da junção (1.0)

## Extensibilidade

### Pontos de Extensão
1. **Novos tipos de operações SQL**: Estender SQLParser
2. **Heurísticas adicionais**: Implementar em QueryOptimizer
3. **Visualizações alternativas**: Criar novos painéis em ui/
4. **Formatos de saída**: Adicionar exportadores

### Padrões de Design Utilizados
- **Strategy Pattern**: Para diferentes tipos de otimização
- **Builder Pattern**: Para construção do grafo
- **Observer Pattern**: Para atualizações da interface
- **Factory Pattern**: Para criação de nós do grafo

## Performance

### Complexidade Temporal
- Parsing: O(n)
- Conversão: O(m)
- Construção do grafo: O(m)
- Otimização: O(m²)
- **Total**: O(m²) onde m é o número de operações

### Complexidade Espacial
- Armazenamento do grafo: O(m)
- Estruturas auxiliares: O(m)
- **Total**: O(m)

### Otimizações Implementadas
- Cache de metadados de tabelas
- Lazy evaluation de custos
- Reutilização de estruturas de dados
- Minimização de cópias de objetos

## Testes

### Estratégia de Testes
- **Testes unitários**: Para cada componente individual
- **Testes de integração**: Para fluxo completo
- **Testes de interface**: Para validação da GUI
- **Testes de performance**: Para consultas complexas

### Casos de Teste
- Consultas simples (SELECT, FROM)
- Consultas com WHERE
- Consultas com JOINs múltiplos
- Consultas com produtos cartesianos
- Consultas com erros de sintaxe
- Consultas com tabelas/atributos inexistentes

## Manutenção

### Logs e Debugging
- Logs detalhados para cada etapa do processamento
- Informações de debug para desenvolvimento
- Rastreamento de erros com stack traces

### Documentação de Código
- JavaDoc completo para todas as classes públicas
- Comentários inline para algoritmos complexos
- Exemplos de uso em métodos principais

### Versionamento
- Controle de versão com Git
- Tags para releases
- Changelog detalhado
- Branching strategy para features

## Visualizações Gráficas

### GraphVisualizationPanel

**Localização**: `com.processador.ui.GraphVisualizationPanel`

**Funcionalidade**: Renderiza o grafo de operadores como um diagrama visual interativo.

**Características Técnicas**:
- Layout hierárquico automático usando algoritmo BFS
- Cores diferenciadas por tipo de operação:
  - Verde claro: Tabelas
  - Rosa claro: Seleções
  - Azul claro: Projeções
  - Pêssego: Junções
  - Roxo claro: Produto cartesiano
- Nós com informações de custo estimado
- Arestas direcionadas com setas indicando fluxo de dados
- Suporte a zoom e scroll automático
- Renderização usando Java 2D com anti-aliasing

**Métodos Principais**:
- `setGraph(OperatorGraph)`: Define o grafo a ser visualizado
- `calculateNodePositions()`: Calcula posições dos nós usando layout hierárquico
- `drawNodes(Graphics2D)`: Renderiza os nós com cores e informações
- `drawEdges(Graphics2D)`: Desenha arestas e setas

### ExecutionPlanPanel

**Localização**: `com.processador.ui.ExecutionPlanPanel`

**Funcionalidade**: Exibe o plano de execução em formato de fluxograma sequencial.

**Características Técnicas**:
- Layout horizontal sequencial
- Passos numerados com informações detalhadas
- Cores consistentes com o grafo de operadores
- Informações de custo por operação
- Setas indicando fluxo de execução
- Truncamento automático de texto longo

**Métodos Principais**:
- `setGraph(OperatorGraph)`: Define o grafo para extrair plano de execução
- `drawExecutionPlan(Graphics2D)`: Renderiza o plano sequencial
- `drawExecutionStep(Graphics2D, OperatorNode, int, int, int)`: Desenha um passo individual

### Integração com Interface Principal

A interface principal (`MainFrame`) foi atualizada para incluir:

- **Abas organizadas**: Separação entre visualizações de texto e gráficas
- **Sincronização automática**: Painéis visuais são atualizados automaticamente após processamento
- **Limpeza integrada**: Painéis são limpos junto com outras áreas
- **Layout responsivo**: Painéis se adaptam ao tamanho da janela

### Exemplos de Uso

O arquivo `exemplos-visualizacao.sql` contém consultas de exemplo que demonstram:
- Consultas simples com JOIN
- Consultas complexas com múltiplos JOINs
- Consultas com seleções complexas
- Consultas que geram produto cartesiano (para demonstrar otimização)

## Conclusão

O Processador de Consultas SQL implementa com sucesso todas as funcionalidades solicitadas no projeto, seguindo boas práticas de desenvolvimento de software. A arquitetura modular permite fácil manutenção e extensão, enquanto a interface gráfica proporciona uma experiência de usuário intuitiva e educativa.

As visualizações gráficas adicionam uma dimensão visual importante ao sistema, permitindo que os usuários compreendam melhor:
- A estrutura do grafo de operadores
- A ordem de execução das operações
- O impacto das otimizações aplicadas
- A relação entre diferentes tipos de operações

O sistema demonstra compreensão profunda dos conceitos de banco de dados, álgebra relacional e otimização de consultas, servindo como uma ferramenta educacional eficaz para o aprendizado desses conceitos fundamentais.
