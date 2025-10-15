# Documentação Didática - Processador de Consultas SQL

## O que é este sistema?

O **Processador de Consultas SQL** é uma ferramenta educacional que ajuda você a entender como os bancos de dados funcionam por dentro. Imagine que você tem uma pergunta para fazer ao banco de dados (uma consulta SQL), e este sistema mostra exatamente como o banco de dados vai processar essa pergunta, passo a passo.

## Por que isso é importante?

Quando você escreve uma consulta SQL como:
```sql
SELECT nome FROM clientes WHERE idade > 18
```

O banco de dados não executa isso diretamente. Ele precisa:
1. **Entender** o que você quer
2. **Planejar** como buscar os dados
3. **Otimizar** o processo para ser mais rápido
4. **Executar** o plano

Este sistema mostra todos esses passos de forma visual e fácil de entender!

## Como usar o sistema

### 1. Abrindo o programa
- Execute o arquivo `MainFrame.java`
- Uma janela aparecerá com várias áreas de texto
- Já vem com um exemplo de consulta carregado

### 2. Escrevendo sua consulta
Na área **"HU1 - Entrada da Consulta SQL"**, você pode:
- Digitar uma nova consulta SQL
- Usar o exemplo que já está lá
- Testar diferentes tipos de consultas

**Exemplo simples:**
```sql
SELECT nome FROM cliente WHERE idCliente = 1
```

**Exemplo com JOIN:**
```sql
SELECT p.Nome, c.Nome 
FROM Produto p 
JOIN Pedido_has_Produto php ON p.idProduto = php.Produto_idProduto 
JOIN Pedido ped ON php.Pedido_idPedido = ped.idPedido 
JOIN Cliente c ON ped.Cliente_idCliente = c.idCliente 
WHERE p.Preco > 100
```

### 3. Processando a consulta
Clique no botão **"Processar Consulta"** e veja a mágica acontecer! O sistema vai:

1. ✅ **Validar** se sua consulta está correta
2. ✅ **Converter** para álgebra relacional
3. ✅ **Criar** um grafo de operações
4. ✅ **Otimizar** o processo
5. ✅ **Mostrar** o plano de execução

## Entendendo os resultados

### HU1 - Entrada da Consulta SQL
Esta é onde você digita sua pergunta para o banco de dados. O sistema verifica se:
- A sintaxe está correta
- As tabelas existem
- Os campos existem nas tabelas

### HU2 - Álgebra Relacional
Aqui você vê como sua consulta SQL vira uma fórmula matemática. É como traduzir do português para a "linguagem matemática" do banco de dados.

**Exemplo:**
- **SQL:** `SELECT nome FROM cliente WHERE idade > 18`
- **Álgebra:** `π(nome)(σ(idade > 18)(cliente))`

**O que significa:**
- `σ(idade > 18)(cliente)` = "pegue da tabela cliente apenas quem tem idade > 18"
- `π(nome)(...)` = "dentre esses, mostre apenas o campo nome"

### HU3 - Grafo de Operadores
Este é o "mapa" de como o banco vai executar sua consulta. Cada caixinha representa uma operação:

- 🟢 **Verde** = Tabelas (onde estão os dados)
- 🟡 **Rosa** = Seleções (filtros como WHERE)
- 🔵 **Azul** = Projeções (quais campos mostrar)
- 🟠 **Pêssego** = JOINs (juntar tabelas)
- 🔴 **Salmão** = Produto Cartesiano (evitar isso!)

As setas mostram o fluxo: de baixo para cima, como uma árvore de cabeça para baixo.

### HU4 - Estatísticas de Otimização
Aqui você vê como o sistema melhorou sua consulta:
- **Custo Original:** Quanto "trabalho" a consulta original exigiria
- **Custo Otimizado:** Quanto "trabalho" a consulta melhorada exige
- **Melhoria:** Quanto mais rápida ficou (em porcentagem)

### HU5 - Plano de Execução
Esta é a "receita" que o banco de dados vai seguir, passo a passo:
1. Primeiro, ele faz isso...
2. Depois, ele faz aquilo...
3. E por último, ele faz isso...

## Conceitos importantes explicados

### O que é Álgebra Relacional?
É a "linguagem matemática" dos bancos de dados. Em vez de palavras, usa símbolos:
- `σ` (sigma) = seleção (filtro)
- `π` (pi) = projeção (escolher campos)
- `⋈` (bowtie) = junção (juntar tabelas)
- `×` (vezes) = produto cartesiano (evitar!)

### O que é um Grafo de Operadores?
É um desenho que mostra todas as operações que o banco precisa fazer, em que ordem, e como elas se conectam. É como um fluxograma, mas para consultas de banco de dados.

### O que é Otimização?
É o processo de tornar a consulta mais rápida e eficiente. O sistema aplica "truques" como:
- Fazer filtros primeiro (reduzir dados)
- Escolher campos primeiro (reduzir colunas)
- Juntar tabelas na ordem certa
- Evitar operações custosas

### O que são Heurísticas?
São "regras de ouro" que os bancos de dados usam para otimizar consultas:

1. **"Filtre primeiro"** - Se você vai filtrar dados, faça isso antes de juntar tabelas
2. **"Escolha campos primeiro"** - Se você só precisa de alguns campos, pegue só eles
3. **"Junte na ordem certa"** - Comece pelas junções que reduzem mais dados
4. **"Evite produto cartesiano"** - Nunca junte tabelas sem uma condição

## Exemplos práticos

### Exemplo 1: Consulta Simples
```sql
SELECT nome FROM cliente WHERE idade > 18
```

**O que acontece:**
1. Sistema valida: tabela "cliente" existe? campo "nome" existe? campo "idade" existe?
2. Converte para: `π(nome)(σ(idade > 18)(cliente))`
3. Cria grafo: Tabela → Filtro → Projeção
4. Otimiza: Já está otimizado!
5. Plano: 1) Pegar tabela cliente, 2) Filtrar idade > 18, 3) Mostrar só nome

### Exemplo 2: Consulta com JOIN
```sql
SELECT c.nome, p.nome 
FROM cliente c 
JOIN pedido p ON c.id = p.cliente_id 
WHERE c.idade = 'São Paulo'
```

**O que acontece:**
1. Sistema valida todas as tabelas e campos
2. Converte para álgebra relacional
3. Cria grafo com JOIN
4. Otimiza: Move filtro para antes do JOIN
5. Plano otimizado: Filtra clientes primeiro, depois junta com pedidos

## Dicas para usar o sistema

### ✅ Faça isso:
- Comece com consultas simples
- Teste diferentes tipos de JOINs
- Compare custos antes e depois da otimização
- Observe como o grafo muda com a otimização

### ❌ Evite isso:
- Consultas muito complexas no início
- Produtos cartesianos (sem condição de JOIN)
- Campos que não existem nas tabelas

## Tabelas disponíveis no sistema

O sistema tem um banco de dados de exemplo com estas tabelas:

- **Categoria** (idCategoria, Descricao)
- **Produto** (idProduto, Nome, Descricao, Preco, QuantEstoque, Categoria_idCategoria)
- **Cliente** (idCliente, Nome, Email, Nascimento, Senha, TipoCliente_idTipoCliente, DataRegistro)
- **Pedido** (idPedido, Status_idStatus, DataPedido, ValorTotalPedido, Cliente_idCliente)
- **Pedido_has_Produto** (idPedidoProduto, Pedido_idPedido, Produto_idProduto, Quantidade, PrecoUnitario)

E outras tabelas relacionadas. Use essas tabelas para testar suas consultas!

## Resolução de problemas

### "Tabela não encontrada"
- Verifique se o nome da tabela está correto
- Use os nomes das tabelas listadas acima
- Lembre-se: o sistema é case-insensitive

### "Coluna não encontrada"
- Verifique se o campo existe na tabela
- Use a notação "tabela.campo" quando necessário
- Exemplo: "cliente.nome" em vez de só "nome"

### "Erro de sintaxe"
- Verifique se não esqueceu vírgulas
- Confirme se os parênteses estão balanceados
- Use aspas simples para strings: 'São Paulo'

## Aprendendo mais

### Conceitos para estudar:
1. **SQL básico** - SELECT, FROM, WHERE, JOIN
2. **Álgebra relacional** - σ, π, ⋈, ×
3. **Otimização de consultas** - Heurísticas e custos
4. **Estruturas de dados** - Grafos e árvores
5. **Algoritmos** - Parsing e otimização

### Próximos passos:
- Experimente com consultas mais complexas
- Compare diferentes estratégias de JOIN
- Observe como a otimização melhora a performance
- Estude os algoritmos por trás do sistema

## Conclusão

Este sistema é uma ferramenta poderosa para entender como os bancos de dados funcionam. Use-o para:
- Aprender conceitos de banco de dados
- Entender otimização de consultas
- Visualizar como consultas são processadas
- Praticar SQL e álgebra relacional

Lembre-se: a melhor forma de aprender é experimentando! Teste diferentes consultas, observe os resultados, e faça perguntas. O sistema está aqui para ajudar você a entender esses conceitos fundamentais de banco de dados.

**Boa sorte com seus estudos! 🚀**
