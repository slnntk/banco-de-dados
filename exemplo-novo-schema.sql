-- Exemplo de consulta que funciona com o novo schema
-- Schema: Tb1, Tb2, Tb3

-- Consulta principal do projeto
SELECT tb1.Nome, tb3.sal
FROM Tb1 tb1
JOIN Tb2 tb2 ON tb1.pk = tb2.fk
JOIN Tb3 tb3 ON tb2.pk = tb3.fk
WHERE tb1.id > 300 AND tb3.sal <> 0;

-- Consulta simples com uma tabela
SELECT tb1.Nome
FROM Tb1 tb1
WHERE tb1.id > 100;

-- Consulta com JOIN simples
SELECT tb1.Nome, tb2.pk
FROM Tb1 tb1
JOIN Tb2 tb2 ON tb1.pk = tb2.fk;

-- Consulta com seleção complexa
SELECT tb1.Nome, tb3.sal
FROM Tb1 tb1
JOIN Tb2 tb2 ON tb1.pk = tb2.fk
JOIN Tb3 tb3 ON tb2.pk = tb3.fk
WHERE tb1.id > 200 AND tb3.sal > 1000;

-- Consulta com projeção simples
SELECT tb3.sal
FROM Tb3 tb3
WHERE tb3.sal <> 0;
