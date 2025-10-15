-- Exemplos de consultas SQL para testar no Processador de Consultas
-- Copie e cole estas consultas na interface gráfica

-- ============================================
-- CONSULTAS SIMPLES
-- ============================================

-- 1. Consulta básica com SELECT e FROM
SELECT nome FROM cliente;

-- 2. Consulta com WHERE
SELECT nome FROM cliente WHERE idCliente = 1;

-- 3. Consulta com múltiplas colunas
SELECT nome, email FROM cliente WHERE idCliente > 5;

-- 4. Consulta com operadores de comparação
SELECT nome, preco FROM produto WHERE preco > 100;

-- 5. Consulta com AND
SELECT nome FROM produto WHERE preco > 50 AND preco < 200;

-- ============================================
-- CONSULTAS COM JOIN
-- ============================================

-- 6. JOIN simples entre duas tabelas
SELECT c.nome, p.nome 
FROM cliente c 
JOIN pedido p ON c.idCliente = p.Cliente_idCliente;

-- 7. JOIN com WHERE
SELECT c.nome, p.ValorTotalPedido 
FROM cliente c 
JOIN pedido p ON c.idCliente = p.Cliente_idCliente 
WHERE p.ValorTotalPedido > 500;

-- 8. Múltiplos JOINs
SELECT c.nome, p.nome, php.Quantidade 
FROM cliente c 
JOIN pedido ped ON c.idCliente = ped.Cliente_idCliente 
JOIN pedido_has_produto php ON ped.idPedido = php.Pedido_idPedido 
JOIN produto p ON php.Produto_idProduto = p.idProduto;

-- 9. JOIN com condições complexas
SELECT c.nome, p.nome, php.PrecoUnitario 
FROM cliente c 
JOIN pedido ped ON c.idCliente = ped.Cliente_idCliente 
JOIN pedido_has_produto php ON ped.idPedido = php.Pedido_idPedido 
JOIN produto p ON php.Produto_idProduto = p.idProduto 
WHERE php.Quantidade > 2 AND p.preco < 100;

-- ============================================
-- CONSULTAS COMPLEXAS
-- ============================================

-- 10. Consulta com múltiplas condições WHERE
SELECT c.nome, p.nome, php.Quantidade 
FROM cliente c 
JOIN pedido ped ON c.idCliente = ped.Cliente_idCliente 
JOIN pedido_has_produto php ON ped.idPedido = php.Pedido_idPedido 
JOIN produto p ON php.Produto_idProduto = p.idProduto 
WHERE c.TipoCliente_idTipoCliente = 1 AND p.preco > 50 AND php.Quantidade >= 1;

-- 11. Consulta com JOIN em cadeia
SELECT cat.Descricao, p.nome, p.preco 
FROM categoria cat 
JOIN produto p ON cat.idCategoria = p.Categoria_idCategoria 
JOIN pedido_has_produto php ON p.idProduto = php.Produto_idProduto 
JOIN pedido ped ON php.Pedido_idPedido = ped.idPedido 
WHERE ped.ValorTotalPedido > 200;

-- 12. Consulta com múltiplas tabelas e condições
SELECT c.nome, p.nome, php.Quantidade, php.PrecoUnitario 
FROM cliente c 
JOIN pedido ped ON c.idCliente = ped.Cliente_idCliente 
JOIN pedido_has_produto php ON ped.idPedido = php.Pedido_idPedido 
JOIN produto p ON php.Produto_idProduto = p.idProduto 
WHERE c.TipoCliente_idTipoCliente = 1 AND p.preco > 100 AND php.Quantidade > 1;

-- ============================================
-- CONSULTAS PARA TESTAR OTIMIZAÇÃO
-- ============================================

-- 13. Consulta que beneficia de pushdown de seleção
SELECT c.nome, p.nome 
FROM cliente c 
JOIN pedido ped ON c.idCliente = ped.Cliente_idCliente 
JOIN pedido_has_produto php ON ped.idPedido = php.Pedido_idPedido 
JOIN produto p ON php.Produto_idProduto = p.idProduto 
WHERE c.idCliente = 1;

-- 14. Consulta com projeção específica
SELECT c.nome, p.nome 
FROM cliente c 
JOIN pedido ped ON c.idCliente = ped.Cliente_idCliente 
JOIN pedido_has_produto php ON ped.idPedido = php.Pedido_idPedido 
JOIN produto p ON php.Produto_idProduto = p.idProduto;

-- 15. Consulta com múltiplas condições AND
SELECT c.nome, p.nome, php.Quantidade 
FROM cliente c 
JOIN pedido ped ON c.idCliente = ped.Cliente_idCliente 
JOIN pedido_has_produto php ON ped.idPedido = php.Pedido_idPedido 
JOIN produto p ON php.Produto_idProduto = p.idProduto 
WHERE c.TipoCliente_idTipoCliente = 1 AND p.preco > 50 AND php.Quantidade > 1 AND ped.ValorTotalPedido > 100;

-- ============================================
-- CONSULTAS COM ERROS (para testar validação)
-- ============================================

-- 16. Consulta com tabela inexistente (deve dar erro)
-- SELECT nome FROM tabela_inexistente;

-- 17. Consulta com campo inexistente (deve dar erro)
-- SELECT campo_inexistente FROM cliente;

-- 18. Consulta com sintaxe inválida (deve dar erro)
-- SELECT nome FROM cliente WHERE;

-- ============================================
-- DICAS DE USO
-- ============================================

/*
DICAS PARA USAR ESTAS CONSULTAS:

1. Comece com as consultas simples (1-5)
2. Teste as consultas com JOIN (6-9)
3. Experimente as consultas complexas (10-12)
4. Compare os custos antes e depois da otimização
5. Observe como o grafo de operadores muda
6. Teste as consultas com erro para ver a validação

OBSERVAÇÕES:
- Todas as consultas usam as tabelas definidas no projeto
- Os nomes das tabelas e campos são case-insensitive
- O sistema valida a existência de tabelas e campos
- A otimização aplica heurísticas automaticamente
- Compare sempre o custo original vs otimizado

TABELAS DISPONÍVEIS:
- Categoria (idCategoria, Descricao)
- Produto (idProduto, Nome, Descricao, Preco, QuantEstoque, Categoria_idCategoria)
- Cliente (idCliente, Nome, Email, Nascimento, Senha, TipoCliente_idTipoCliente, DataRegistro)
- Pedido (idPedido, Status_idStatus, DataPedido, ValorTotalPedido, Cliente_idCliente)
- Pedido_has_Produto (idPedidoProduto, Pedido_idPedido, Produto_idProduto, Quantidade, PrecoUnitario)
*/
