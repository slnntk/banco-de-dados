-- Exemplos de consultas para testar as visualizações gráficas
-- Copie e cole estas consultas na interface gráfica

-- Exemplo 1: Consulta simples com JOIN
SELECT c.Nome, p.DataPedido 
FROM Cliente c 
JOIN Pedido p ON c.idCliente = p.Cliente_idCliente 
WHERE c.Nome = 'João'

-- Exemplo 2: Consulta com múltiplos JOINs
SELECT c.Nome, pr.Nome, pp.Quantidade
FROM Cliente c
JOIN Pedido p ON c.idCliente = p.Cliente_idCliente
JOIN Pedido_has_Produto pp ON p.idPedido = pp.Pedido_idPedido
JOIN Produto pr ON pp.Produto_idProduto = pr.idProduto
WHERE c.Nome = 'Maria'

-- Exemplo 3: Consulta com seleção complexa
SELECT p.Nome, p.Preco, c.Descricao
FROM Produto p
JOIN Categoria c ON p.Categoria_idCategoria = c.idCategoria
WHERE p.Preco > 100 AND c.Descricao = 'Eletrônicos'

-- Exemplo 4: Consulta com múltiplas condições
SELECT c.Nome, p.DataPedido, s.Descricao
FROM Cliente c
JOIN Pedido p ON c.idCliente = p.Cliente_idCliente
JOIN Status s ON p.Status_idStatus = s.idStatus
WHERE c.Nome LIKE 'A%' AND p.DataPedido > '2023-01-01' AND s.Descricao = 'Entregue'

-- Exemplo 5: Consulta com projeção simples
SELECT Nome, Email
FROM Cliente
WHERE Nome = 'Ana'

-- Exemplo 6: Consulta com produto cartesiano (para demonstrar otimização)
SELECT c.Nome, p.Nome
FROM Cliente c, Produto p
WHERE c.Nome = 'João'
