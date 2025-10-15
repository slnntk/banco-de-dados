package com.processador.parser;

import com.processador.model.DatabaseSchema;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parser SQL que valida sintaxe e verifica existência de tabelas e atributos.
 * Suporta comandos SELECT, FROM, WHERE, JOIN, ON com operadores básicos.
 */
public class SQLParser {
    private DatabaseSchema schema;
    
    // Padrões regex para validação
    private static final Pattern SELECT_PATTERN = Pattern.compile(
        "SELECT\\s+([^\\s,]+(?:\\s*,\\s*[^\\s,]+)*)\\s+FROM", 
        Pattern.CASE_INSENSITIVE
    );
    
    private static final Pattern FROM_PATTERN = Pattern.compile(
        "FROM\\s+([^\\s,]+(?:\\s*,\\s*[^\\s,]+)*)", 
        Pattern.CASE_INSENSITIVE
    );
    
    private static final Pattern JOIN_PATTERN = Pattern.compile(
        "(INNER|LEFT|RIGHT|FULL)?\\s*JOIN\\s+([^\\s]+(?:\\s+[^\\s]+)?)\\s+ON\\s+([^\\s]+\\s*[=<>!]+\\s*[^\\s]+)", 
        Pattern.CASE_INSENSITIVE
    );
    
    private static final Pattern WHERE_PATTERN = Pattern.compile(
        "WHERE\\s+(.+)", 
        Pattern.CASE_INSENSITIVE
    );
    
    private static final Pattern OPERATOR_PATTERN = Pattern.compile(
        "\\s*(<=|>=|<>|!=|=|<|>)\\s*"
    );
    
    private static final Pattern LOGICAL_OPERATOR_PATTERN = Pattern.compile(
        "\\s+(AND|OR)\\s+", 
        Pattern.CASE_INSENSITIVE
    );

    public SQLParser(DatabaseSchema schema) {
        this.schema = schema;
    }

    /**
     * Parseia e valida uma consulta SQL.
     * @param query Consulta SQL a ser parseada
     * @return SQLQuery parseada
     * @throws SQLParseException se houver erro na validação
     */
    public SQLQuery parse(String query) throws SQLParseException {
        if (query == null || query.trim().isEmpty()) {
            throw new SQLParseException("Consulta SQL não pode ser vazia");
        }

        // Normaliza a consulta (remove espaços extras, converte para minúsculas para processamento)
        String normalizedQuery = normalizeQuery(query);
        
        SQLQuery sqlQuery = new SQLQuery();
        sqlQuery.setOriginalQuery(query);

        try {
            // Parse SELECT
            parseSelect(normalizedQuery, sqlQuery);
            
            // Parse FROM
            parseFrom(normalizedQuery, sqlQuery);
            
            // Parse JOINs
            parseJoins(normalizedQuery, sqlQuery);
            
            // Parse WHERE
            parseWhere(normalizedQuery, sqlQuery);
            
            // Validações finais
            validateQuery(sqlQuery);
            
        } catch (Exception e) {
            throw new SQLParseException("Erro ao parsear consulta: " + e.getMessage());
        }

        return sqlQuery;
    }

    /**
     * Normaliza a consulta removendo espaços extras e preparando para parsing.
     */
    private String normalizeQuery(String query) {
        return query.replaceAll("\\s+", " ").trim();
    }

    /**
     * Parseia a cláusula SELECT.
     */
    private void parseSelect(String query, SQLQuery sqlQuery) throws SQLParseException {
        Matcher matcher = SELECT_PATTERN.matcher(query);
        if (!matcher.find()) {
            throw new SQLParseException("Cláusula SELECT inválida ou ausente");
        }

        String selectClause = matcher.group(1);
        List<String> columns = Arrays.asList(selectClause.split("\\s*,\\s*"));
        
        // Valida se é SELECT * ou colunas específicas
        if (columns.size() == 1 && columns.get(0).equals("*")) {
            sqlQuery.setSelectColumns(Arrays.asList("*"));
        } else {
            sqlQuery.setSelectColumns(columns);
        }
    }

    /**
     * Parseia a cláusula FROM.
     */
    private void parseFrom(String query, SQLQuery sqlQuery) throws SQLParseException {
        Matcher matcher = FROM_PATTERN.matcher(query);
        if (!matcher.find()) {
            throw new SQLParseException("Cláusula FROM inválida ou ausente");
        }

        String fromClause = matcher.group(1);
        List<String> tables = new ArrayList<>();
        
        // Processa cada tabela, removendo aliases
        for (String table : fromClause.split("\\s*,\\s*")) {
            // Se tem espaço, pega apenas a primeira parte (nome da tabela)
            String tableName = table.split("\\s+")[0];
            tables.add(tableName);
        }
        
        sqlQuery.setFromTables(tables);
    }

    /**
     * Parseia as cláusulas JOIN.
     */
    private void parseJoins(String query, SQLQuery sqlQuery) throws SQLParseException {
        Matcher matcher = JOIN_PATTERN.matcher(query);
        List<SQLQuery.JoinClause> joins = new ArrayList<>();
        
        while (matcher.find()) {
            String joinType = matcher.group(1);
            if (joinType == null) {
                joinType = "INNER";
            }
            String tableWithAlias = matcher.group(2);
            // Remove alias (pega apenas o primeiro token)
            String tableName = tableWithAlias.split("\\s+")[0];
            String onCondition = matcher.group(3);
            
            joins.add(new SQLQuery.JoinClause(joinType.toUpperCase(), tableName, onCondition));
        }
        
        sqlQuery.setJoins(joins);
    }

    /**
     * Parseia a cláusula WHERE.
     */
    private void parseWhere(String query, SQLQuery sqlQuery) throws SQLParseException {
        Matcher matcher = WHERE_PATTERN.matcher(query);
        if (!matcher.find()) {
            return; // WHERE é opcional
        }

        String whereClause = matcher.group(1);
        List<SQLQuery.WhereCondition> conditions = parseWhereConditions(whereClause);
        sqlQuery.setWhereConditions(conditions);
    }

    /**
     * Parseia as condições WHERE.
     */
    private List<SQLQuery.WhereCondition> parseWhereConditions(String whereClause) throws SQLParseException {
        List<SQLQuery.WhereCondition> conditions = new ArrayList<>();
        
        // Divide por operadores lógicos
        String[] parts = LOGICAL_OPERATOR_PATTERN.split(whereClause);
        
        for (int i = 0; i < parts.length; i++) {
            String condition = parts[i].trim();
            Matcher opMatcher = OPERATOR_PATTERN.matcher(condition);
            
            if (opMatcher.find()) {
                String operator = opMatcher.group(1);
                String[] operands = condition.split("\\s*" + Pattern.quote(operator) + "\\s*");
                
                if (operands.length == 2) {
                    String leftOp = operands[0].trim();
                    String rightOp = operands[1].trim();
                    
                    SQLQuery.WhereCondition whereCondition = new SQLQuery.WhereCondition(leftOp, operator, rightOp);
                    
                    // Adiciona operador lógico se não for a primeira condição
                    if (i > 0) {
                        // Procura pelo operador lógico na string original
                        String logicalOp = extractLogicalOperator(whereClause, condition);
                        whereCondition.setLogicalOperator(logicalOp);
                    }
                    
                    conditions.add(whereCondition);
                } else {
                    throw new SQLParseException("Condição WHERE inválida: " + condition);
                }
            } else {
                throw new SQLParseException("Operador inválido na condição: " + condition);
            }
        }
        
        return conditions;
    }

    /**
     * Extrai o operador lógico de uma string.
     */
    private String extractLogicalOperator(String originalWhere, String currentCondition) {
        // Procura por AND ou OR na string original
        if (originalWhere.toUpperCase().contains(" AND ")) {
            return "AND";
        } else if (originalWhere.toUpperCase().contains(" OR ")) {
            return "OR";
        }
        return null;
    }

    /**
     * Valida a consulta parseada.
     */
    private void validateQuery(SQLQuery sqlQuery) throws SQLParseException {
        // Valida tabelas
        for (String table : sqlQuery.getFromTables()) {
            if (!schema.tableExists(table)) {
                throw new SQLParseException("Tabela não encontrada: " + table);
            }
        }
        
        // Valida tabelas em JOINs
        for (SQLQuery.JoinClause join : sqlQuery.getJoins()) {
            if (!schema.tableExists(join.getTableName())) {
                throw new SQLParseException("Tabela não encontrada no JOIN: " + join.getTableName());
            }
        }
        
        // Valida colunas SELECT (se não for *)
        if (!sqlQuery.getSelectColumns().contains("*")) {
            for (String column : sqlQuery.getSelectColumns()) {
                if (!isValidColumn(column, sqlQuery)) {
                    throw new SQLParseException("Coluna não encontrada: " + column);
                }
            }
        }
        
        // Valida operadores
        for (SQLQuery.WhereCondition condition : sqlQuery.getWhereConditions()) {
            if (!isValidOperator(condition.getOperator())) {
                throw new SQLParseException("Operador inválido: " + condition.getOperator());
            }
        }
    }

    /**
     * Verifica se uma coluna é válida.
     */
    private boolean isValidColumn(String column, SQLQuery sqlQuery) {
        // Se a coluna contém ponto, verifica tabela.coluna ou alias.coluna
        if (column.contains(".")) {
            String[] parts = column.split("\\.");
            if (parts.length == 2) {
                String tableOrAlias = parts[0];
                String columnName = parts[1];
                
                // Primeiro tenta como nome de tabela
                if (schema.tableExists(tableOrAlias) && schema.attributeExists(tableOrAlias, columnName)) {
                    return true;
                }
                
                // Se não encontrou, tenta como alias - verifica em todas as tabelas
                for (String table : sqlQuery.getFromTables()) {
                    if (schema.attributeExists(table, columnName)) {
                        return true;
                    }
                }
                
                for (SQLQuery.JoinClause join : sqlQuery.getJoins()) {
                    if (schema.attributeExists(join.getTableName(), columnName)) {
                        return true;
                    }
                }
            }
        }
        
        // Se não contém ponto, verifica em todas as tabelas
        for (String table : sqlQuery.getFromTables()) {
            if (schema.attributeExists(table, column)) {
                return true;
            }
        }
        
        for (SQLQuery.JoinClause join : sqlQuery.getJoins()) {
            if (schema.attributeExists(join.getTableName(), column)) {
                return true;
            }
        }
        
        return false;
    }

    /**
     * Verifica se um operador é válido.
     */
    private boolean isValidOperator(String operator) {
        return Arrays.asList("=", ">", "<", "<=", ">=", "<>", "!=").contains(operator);
    }

    /**
     * Exceção customizada para erros de parsing SQL.
     */
    public static class SQLParseException extends Exception {
        public SQLParseException(String message) {
            super(message);
        }
    }
}
