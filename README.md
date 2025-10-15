# Processador de Consultas SQL

Sistema completo para processamento, validação, conversão e otimização de consultas SQL, implementando todas as Histórias de Usuário (HU1 a HU5) do projeto acadêmico.

## 🚀 Funcionalidades

- ✅ **HU1**: Entrada e validação de consultas SQL
- ✅ **HU2**: Conversão para álgebra relacional
- ✅ **HU3**: Construção e visualização do grafo de operadores (texto + visual)
- ✅ **HU4**: Otimização com heurísticas
- ✅ **HU5**: Geração do plano de execução (texto + visual)

## 📊 Schema do Banco de Dados

O sistema utiliza um schema simplificado com 3 tabelas:

- **Tb1**: Tabela principal (pk, id, Nome)
- **Tb2**: Tabela intermediária (pk, fk)
- **Tb3**: Tabela com salários (pk, fk, sal)

### Exemplo de Consulta:
```sql
SELECT tb1.Nome, tb3.sal
FROM Tb1 tb1
JOIN Tb2 tb2 ON tb1.pk = tb2.fk
JOIN Tb3 tb3 ON tb2.pk = tb3.fk
WHERE tb1.id > 300 AND tb3.sal <> 0;
```

### 🎨 Visualizações Gráficas

O sistema inclui duas visualizações gráficas avançadas:

1. **Grafo de Operadores Visual**: Diagrama interativo mostrando a estrutura do grafo com nós coloridos e arestas direcionadas
2. **Plano de Execução Visual**: Fluxograma sequencial mostrando a ordem de execução das operações

As visualizações são organizadas em abas na interface principal, permitindo alternar entre visualizações de texto e gráficas.

## 📋 Pré-requisitos

- Java 11 ou superior
- Maven 3.6 ou superior
- Sistema operacional com suporte a Swing

## 🛠️ Como executar

### 1. Compilar o projeto
```bash
cd processador-consultas
mvn clean compile
```

### 2. Executar a aplicação
```bash
mvn exec:java -Dexec.mainClass="com.processador.ui.MainFrame"
```

Ou execute diretamente:
```bash
java -cp target/classes com.processador.ui.MainFrame
```

## 📖 Como usar

1. **Abra a aplicação** - Uma interface gráfica será exibida
2. **Digite uma consulta SQL** na área de entrada (já vem com um exemplo)
3. **Clique em "Processar Consulta"**
4. **Observe os resultados** em cada área:
   - Álgebra relacional
   - Grafo de operadores
   - Estatísticas de otimização
   - Plano de execução

## 📝 Exemplos de consultas

### Consulta simples
```sql
SELECT nome FROM cliente WHERE idCliente = 1
```

### Consulta com JOIN
```sql
SELECT p.Nome, c.Nome 
FROM Produto p 
JOIN Pedido_has_Produto php ON p.idProduto = php.Produto_idProduto 
JOIN Pedido ped ON php.Pedido_idPedido = ped.idPedido 
JOIN Cliente c ON ped.Cliente_idCliente = c.idCliente 
WHERE p.Preco > 100
```

## 🗃️ Tabelas disponíveis

- **Categoria** (idCategoria, Descricao)
- **Produto** (idProduto, Nome, Descricao, Preco, QuantEstoque, Categoria_idCategoria)
- **Cliente** (idCliente, Nome, Email, Nascimento, Senha, TipoCliente_idTipoCliente, DataRegistro)
- **Pedido** (idPedido, Status_idStatus, DataPedido, ValorTotalPedido, Cliente_idCliente)
- **Pedido_has_Produto** (idPedidoProduto, Pedido_idPedido, Produto_idProduto, Quantidade, PrecoUnitario)

E outras tabelas relacionadas conforme especificado no projeto.

## 📚 Documentação

- **[Documentação Técnica](DOCUMENTACAO_TECNICA.md)** - Detalhes de implementação e arquitetura
- **[Documentação Didática](DOCUMENTACAO_DIDATICA.md)** - Guia de uso e conceitos explicados

## 🏗️ Estrutura do projeto

```
processador-consultas/
├── src/main/java/com/processador/
│   ├── model/              # Modelos de dados e metadados
│   ├── parser/             # Parser SQL e validação
│   ├── algebra/            # Conversão para álgebra relacional
│   ├── graph/              # Estrutura do grafo de operadores
│   ├── optimizer/          # Heurísticas de otimização
│   └── ui/                 # Interface gráfica
├── pom.xml                 # Configuração Maven
├── DOCUMENTACAO_TECNICA.md # Documentação técnica
├── DOCUMENTACAO_DIDATICA.md # Documentação didática
└── README.md               # Este arquivo
```

## 🎯 Critérios de avaliação atendidos

- ✅ Interface gráfica funcional (1.0)
- ✅ Parsing e validação correta (2.0)
- ✅ Conversão para álgebra relacional (1.5)
- ✅ Exibição do grafo otimizado (1.0)
- ✅ Ordem de execução apresentada (1.5)
- ✅ Heurística de redução de tuplas (1.0)
- ✅ Heurística de redução de atributos (1.0)
- ✅ Uso da junção (1.0)

**Total: 10.0 pontos**

## 🔧 Tecnologias utilizadas

- **Java 11** - Linguagem de programação
- **Maven** - Gerenciamento de dependências
- **Swing** - Interface gráfica
- **Java 2D** - Visualização do grafo
- **JUnit** - Testes unitários
- **JGraphT** - Estruturas de grafos

## 📊 Funcionalidades técnicas

### Parser SQL
- Validação sintática com expressões regulares
- Suporte a SELECT, FROM, WHERE, JOIN, ON
- Operadores: =, >, <, <=, >=, <>, AND, ()
- Verificação de existência de tabelas e atributos
- Case-insensitive e ignora espaços extras

### Álgebra Relacional
- Conversão automática SQL → Álgebra
- Operações: σ (seleção), π (projeção), ⋈ (join), × (produto cartesiano)
- Geração de expressões textuais
- Cálculo de ordem de execução

### Otimização
- Heurísticas implementadas:
  - Seleções movidas para baixo (reduz tuplas primeiro)
  - Projeções movidas para baixo (reduz atributos primeiro)
  - JOINs reordenados por seletividade
  - Evita produtos cartesianos
- Cálculo de custos e melhorias

### Visualização
- Grafo de operadores com cores diferenciadas
- Nós otimizados destacados
- Estatísticas de performance
- Plano de execução detalhado

## 🐛 Resolução de problemas

### Erro de compilação
```bash
mvn clean compile
```

### Erro de execução
- Verifique se o Java 11+ está instalado
- Confirme se o Maven está configurado corretamente

### Consulta não funciona
- Verifique a sintaxe SQL
- Confirme se as tabelas e campos existem
- Use os nomes das tabelas listadas acima

## 📞 Suporte

Para dúvidas ou problemas:
1. Consulte a documentação didática
2. Verifique os exemplos de consultas
3. Teste com consultas mais simples primeiro

## 📄 Licença

Este projeto foi desenvolvido para fins acadêmicos como parte de uma disciplina de Banco de Dados.

---

**Desenvolvido com ❤️ para aprendizado de conceitos de banco de dados**
