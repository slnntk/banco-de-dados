package com.processador.algebra;

import com.processador.parser.SQLQuery;
import java.util.*;

/**
 * Classe que representa uma expressão de álgebra relacional.
 * Converte consultas SQL para notação de álgebra relacional.
 */
public class RelationalAlgebra {
    private String expression;
    private List<RelationalOperation> operations;

    public RelationalAlgebra() {
        this.operations = new ArrayList<>();
    }

    public String getExpression() {
        return expression;
    }

    public void setExpression(String expression) {
        this.expression = expression;
    }

    public List<RelationalOperation> getOperations() {
        return operations;
    }

    public void setOperations(List<RelationalOperation> operations) {
        this.operations = operations;
    }

    /**
     * Classe que representa uma operação de álgebra relacional.
     */
    public static class RelationalOperation {
        private OperationType type;
        private String tableName;
        private List<String> attributes;
        private String condition;
        private List<RelationalOperation> operands;

        public RelationalOperation(OperationType type) {
            this.type = type;
            this.attributes = new ArrayList<>();
            this.operands = new ArrayList<>();
        }

        public OperationType getType() {
            return type;
        }

        public String getTableName() {
            return tableName;
        }

        public void setTableName(String tableName) {
            this.tableName = tableName;
        }

        public List<String> getAttributes() {
            return attributes;
        }

        public void setAttributes(List<String> attributes) {
            this.attributes = attributes;
        }

        public String getCondition() {
            return condition;
        }

        public void setCondition(String condition) {
            this.condition = condition;
        }

        public List<RelationalOperation> getOperands() {
            return operands;
        }

        public void setOperands(List<RelationalOperation> operands) {
            this.operands = operands;
        }

        public void addOperand(RelationalOperation operand) {
            this.operands.add(operand);
        }

        @Override
        public String toString() {
            switch (type) {
                case SELECTION:
                    return "σ(" + condition + ")";
                case PROJECTION:
                    return "π(" + String.join(", ", attributes) + ")";
                case JOIN:
                    return "⋈";
                case NATURAL_JOIN:
                    return "⋈";
                case CARTESIAN_PRODUCT:
                    return "×";
                case TABLE:
                    return tableName;
                default:
                    return type.toString();
            }
        }
    }

    /**
     * Enum que define os tipos de operações de álgebra relacional.
     */
    public enum OperationType {
        SELECTION,      // σ (sigma)
        PROJECTION,     // π (pi)
        JOIN,           // ⋈ (bowtie)
        NATURAL_JOIN,   // ⋈ (bowtie natural)
        CARTESIAN_PRODUCT, // × (times)
        TABLE           // Tabela base
    }

    /**
     * Converte uma consulta SQL para álgebra relacional.
     * @param sqlQuery Consulta SQL parseada
     * @return Expressão de álgebra relacional
     */
    public static RelationalAlgebra convertFromSQL(SQLQuery sqlQuery) {
        RelationalAlgebra algebra = new RelationalAlgebra();
        List<RelationalOperation> operations = new ArrayList<>();

        // 1. Começa com as tabelas base
        List<RelationalOperation> tableOperations = new ArrayList<>();
        for (String table : sqlQuery.getFromTables()) {
            RelationalOperation tableOp = new RelationalOperation(OperationType.TABLE);
            tableOp.setTableName(table);
            tableOperations.add(tableOp);
        }

        // 2. Adiciona JOINs se existirem
        RelationalOperation currentOperation = null;
        if (tableOperations.size() == 1) {
            currentOperation = tableOperations.get(0);
        } else if (tableOperations.size() > 1) {
            // Produto cartesiano inicial se múltiplas tabelas sem JOIN explícito
            currentOperation = new RelationalOperation(OperationType.CARTESIAN_PRODUCT);
            currentOperation.setOperands(tableOperations);
        }

        // Processa JOINs explícitos
        for (SQLQuery.JoinClause join : sqlQuery.getJoins()) {
            RelationalOperation joinOp = new RelationalOperation(OperationType.JOIN);
            RelationalOperation rightTable = new RelationalOperation(OperationType.TABLE);
            rightTable.setTableName(join.getTableName());
            
            if (currentOperation == null) {
                // Primeiro JOIN
                RelationalOperation leftTable = new RelationalOperation(OperationType.TABLE);
                leftTable.setTableName(sqlQuery.getFromTables().get(0));
                joinOp.addOperand(leftTable);
            } else {
                joinOp.addOperand(currentOperation);
            }
            
            joinOp.addOperand(rightTable);
            joinOp.setCondition(join.getOnCondition());
            currentOperation = joinOp;
        }

        // 3. Aplica heurísticas de otimização ANTES de construir o grafo
        // Heurística 1: Redução de tuplas - aplica seleções antes das junções
        currentOperation = applySelectionPushdown(currentOperation, sqlQuery.getWhereConditions());
        
        // Heurística 2: Redução de campos - aplica projeções antes das junções
        currentOperation = applyProjectionPushdown(currentOperation, sqlQuery.getSelectColumns(), sqlQuery);

        // 4. Adiciona projeção final (SELECT)
        RelationalOperation projectionOp = new RelationalOperation(OperationType.PROJECTION);
        projectionOp.setAttributes(sqlQuery.getSelectColumns());
        projectionOp.addOperand(currentOperation);
        
        operations.add(projectionOp);
        algebra.setOperations(operations);

        // Gera a expressão textual
        algebra.setExpression(generateExpression(projectionOp));

        return algebra;
    }

    /**
     * Aplica a heurística de redução de tuplas (selection pushdown).
     * Move seleções para o mais próximo possível das tabelas.
     */
    private static RelationalOperation applySelectionPushdown(RelationalOperation currentOperation, 
                                                           List<SQLQuery.WhereCondition> whereConditions) {
        if (whereConditions.isEmpty()) {
            return currentOperation;
        }
        
        // Para cada condição WHERE, aplica a seleção na tabela apropriada
        for (SQLQuery.WhereCondition condition : whereConditions) {
            currentOperation = pushSelectionToTable(currentOperation, condition);
        }
        
        return currentOperation;
    }
    
    /**
     * Empurra uma seleção para a tabela mais apropriada.
     */
    private static RelationalOperation pushSelectionToTable(RelationalOperation operation, 
                                                          SQLQuery.WhereCondition condition) {
        String conditionStr = formatCondition(condition);
        
        // Se a operação é uma junção, aplica a seleção nos operandos apropriados
        if (operation.getType() == OperationType.JOIN || operation.getType() == OperationType.CARTESIAN_PRODUCT) {
            return applySelectionToJoinOperands(operation, condition, conditionStr);
        }
        
        // Se é uma tabela, aplica a seleção diretamente
        if (operation.getType() == OperationType.TABLE) {
            if (conditionAppliesToTable(condition, operation.getTableName())) {
                RelationalOperation selectionOp = new RelationalOperation(OperationType.SELECTION);
                selectionOp.setCondition(conditionStr);
                selectionOp.addOperand(operation);
                return selectionOp;
            }
        }
        
        // Se é uma seleção ou projeção, aplica recursivamente nos operandos
        if (operation.getType() == OperationType.SELECTION || operation.getType() == OperationType.PROJECTION) {
            if (!operation.getOperands().isEmpty()) {
                RelationalOperation operand = operation.getOperands().get(0);
                RelationalOperation optimizedOperand = pushSelectionToTable(operand, condition);
                operation.getOperands().set(0, optimizedOperand);
            }
        }
        
        return operation;
    }
    
    /**
     * Aplica seleção aos operandos de uma junção.
     */
    private static RelationalOperation applySelectionToJoinOperands(RelationalOperation joinOp, 
                                                                  SQLQuery.WhereCondition condition,
                                                                  String conditionStr) {
        List<RelationalOperation> newOperands = new ArrayList<>();
        
        for (RelationalOperation operand : joinOp.getOperands()) {
            RelationalOperation optimizedOperand = operand;
            
            // Se a condição se aplica a esta tabela, aplica a seleção
            if (operand.getType() == OperationType.TABLE && 
                conditionAppliesToTable(condition, operand.getTableName())) {
                
                RelationalOperation selectionOp = new RelationalOperation(OperationType.SELECTION);
                selectionOp.setCondition(conditionStr);
                selectionOp.addOperand(operand);
                optimizedOperand = selectionOp;
            }
            // Se é uma junção aninhada, aplica recursivamente
            else if (operand.getType() == OperationType.JOIN || operand.getType() == OperationType.CARTESIAN_PRODUCT) {
                optimizedOperand = applySelectionToJoinOperands(operand, condition, conditionStr);
            }
            
            newOperands.add(optimizedOperand);
        }
        
        joinOp.setOperands(newOperands);
        return joinOp;
    }
    
    /**
     * Aplica a heurística de redução de campos (projection pushdown).
     * Move projeções para o mais próximo possível das tabelas.
     */
    private static RelationalOperation applyProjectionPushdown(RelationalOperation currentOperation, 
                                                            List<String> selectColumns, 
                                                            SQLQuery sqlQuery) {
        if (selectColumns.contains("*")) {
            return currentOperation; // Não otimiza se é SELECT *
        }
        
        return pushProjectionToTables(currentOperation, selectColumns, sqlQuery);
    }
    
    /**
     * Empurra projeções para as tabelas apropriadas.
     */
    private static RelationalOperation pushProjectionToTables(RelationalOperation operation, 
                                                           List<String> selectColumns, 
                                                           SQLQuery sqlQuery) {
        // Se a operação é uma junção, aplica projeções nos operandos
        if (operation.getType() == OperationType.JOIN || operation.getType() == OperationType.CARTESIAN_PRODUCT) {
            return applyProjectionToJoinOperands(operation, selectColumns, sqlQuery);
        }
        
        // Se é uma tabela, aplica projeção se necessário
        if (operation.getType() == OperationType.TABLE) {
            List<String> tableColumns = getColumnsForTable(operation.getTableName(), selectColumns, sqlQuery);
            if (!tableColumns.isEmpty()) {
                RelationalOperation projectionOp = new RelationalOperation(OperationType.PROJECTION);
                projectionOp.setAttributes(tableColumns);
                projectionOp.addOperand(operation);
                return projectionOp;
            }
        }
        
        // Se é uma seleção, aplica recursivamente no operando
        if (operation.getType() == OperationType.SELECTION) {
            if (!operation.getOperands().isEmpty()) {
                RelationalOperation operand = operation.getOperands().get(0);
                RelationalOperation optimizedOperand = pushProjectionToTables(operand, selectColumns, sqlQuery);
                operation.getOperands().set(0, optimizedOperand);
            }
        }
        
        return operation;
    }
    
    /**
     * Aplica projeções aos operandos de uma junção.
     */
    private static RelationalOperation applyProjectionToJoinOperands(RelationalOperation joinOp, 
                                                                  List<String> selectColumns, 
                                                                  SQLQuery sqlQuery) {
        List<RelationalOperation> newOperands = new ArrayList<>();
        
        for (RelationalOperation operand : joinOp.getOperands()) {
            RelationalOperation optimizedOperand = operand;
            
            // Se é uma tabela, aplica projeção se necessário
            if (operand.getType() == OperationType.TABLE) {
                List<String> tableColumns = getColumnsForTable(operand.getTableName(), selectColumns, sqlQuery);
                if (!tableColumns.isEmpty()) {
                    RelationalOperation projectionOp = new RelationalOperation(OperationType.PROJECTION);
                    projectionOp.setAttributes(tableColumns);
                    projectionOp.addOperand(operand);
                    optimizedOperand = projectionOp;
                }
            }
            
            newOperands.add(optimizedOperand);
        }
        
        joinOp.setOperands(newOperands);
        return joinOp;
    }
    
    /**
     * Obtém as colunas necessárias para uma tabela específica.
     */
    private static List<String> getColumnsForTable(String tableName, List<String> selectColumns, SQLQuery sqlQuery) {
        List<String> tableColumns = new ArrayList<>();
        
        for (String column : selectColumns) {
            if (columnBelongsToTable(column, tableName, sqlQuery)) {
                // Remove o prefixo da tabela se existir
                String columnName = column.contains(".") ? column.split("\\.")[1] : column;
                tableColumns.add(columnName);
            }
        }
        
        // Adiciona colunas necessárias para JOINs
        addJoinColumns(tableName, tableColumns, sqlQuery);
        
        return tableColumns;
    }
    
    /**
     * Verifica se uma coluna pertence a uma tabela específica.
     */
    private static boolean columnBelongsToTable(String column, String tableName, SQLQuery sqlQuery) {
        if (column.contains(".")) {
            String[] parts = column.split("\\.");
            if (parts.length == 2) {
                return parts[0].equalsIgnoreCase(tableName);
            }
        }
        
        // Se não tem prefixo, verifica se a coluna existe na tabela
        // (implementação simplificada - em um sistema real, consultaria o schema)
        return true; // Assume que pertence para simplificar
    }
    
    /**
     * Adiciona colunas necessárias para JOINs.
     */
    private static void addJoinColumns(String tableName, List<String> tableColumns, SQLQuery sqlQuery) {
        // Adiciona chaves primárias e estrangeiras necessárias para JOINs
        for (SQLQuery.JoinClause join : sqlQuery.getJoins()) {
            String condition = join.getOnCondition();
            if (condition.contains(tableName + ".")) {
                // Extrai o nome da coluna da condição de JOIN
                String[] parts = condition.split("\\s*=\\s*");
                for (String part : parts) {
                    if (part.contains(tableName + ".")) {
                        String columnName = part.split("\\.")[1];
                        if (!tableColumns.contains(columnName)) {
                            tableColumns.add(columnName);
                        }
                    }
                }
            }
        }
    }

    /**
     * Verifica se uma condição se aplica a uma tabela específica.
     */
    private static boolean conditionAppliesToTable(SQLQuery.WhereCondition condition, String tableName) {
        String leftOperand = condition.getLeftOperand();
        String rightOperand = condition.getRightOperand();
        
        // Verifica se o operando esquerdo se refere à tabela
        if (leftOperand.contains(".")) {
            String[] parts = leftOperand.split("\\.");
            if (parts.length == 2 && parts[0].equalsIgnoreCase(tableName)) {
                return true;
            }
        } else {
            // Verifica se é uma referência direta à tabela (sem ponto)
            if (leftOperand.equalsIgnoreCase(tableName + ".id") || 
                leftOperand.equalsIgnoreCase(tableName + ".pk") ||
                leftOperand.equalsIgnoreCase(tableName + ".sal") ||
                leftOperand.equalsIgnoreCase(tableName + ".nome")) {
                return true;
            }
        }
        
        // Verifica se o operando esquerdo contém o nome da tabela (para casos como "tb1.id")
        if (leftOperand.toLowerCase().startsWith(tableName.toLowerCase() + ".")) {
            return true;
        }
        
        // Verifica se o operando direito se refere à tabela
        if (rightOperand.contains(".")) {
            String[] parts = rightOperand.split("\\.");
            if (parts.length == 2 && parts[0].equalsIgnoreCase(tableName)) {
                return true;
            }
        } else {
            // Verifica se é uma referência direta à tabela (sem ponto)
            if (rightOperand.equalsIgnoreCase(tableName + ".id") || 
                rightOperand.equalsIgnoreCase(tableName + ".pk") ||
                rightOperand.equalsIgnoreCase(tableName + ".sal") ||
                rightOperand.equalsIgnoreCase(tableName + ".nome")) {
                return true;
            }
        }
        
        // Verifica se o operando direito contém o nome da tabela (para casos como "tb3.sal")
        if (rightOperand.toLowerCase().startsWith(tableName.toLowerCase() + ".")) {
            return true;
        }
        
        // Heurística: se a condição contém o nome da tabela, assume que se aplica
        return leftOperand.toLowerCase().contains(tableName.toLowerCase()) ||
               rightOperand.toLowerCase().contains(tableName.toLowerCase());
    }

    /**
     * Formata uma condição WHERE para notação de álgebra relacional.
     */
    private static String formatCondition(SQLQuery.WhereCondition condition) {
        StringBuilder sb = new StringBuilder();
        sb.append(condition.getLeftOperand())
          .append(" ").append(condition.getOperator()).append(" ")
          .append(condition.getRightOperand());
        
        if (condition.getLogicalOperator() != null) {
            sb.append(" ").append(condition.getLogicalOperator());
        }
        
        return sb.toString();
    }

    /**
     * Gera a expressão textual da álgebra relacional.
     */
    private static String generateExpression(RelationalOperation operation) {
        if (operation == null) {
            return "";
        }

        switch (operation.getType()) {
            case SELECTION:
                if (operation.getOperands().isEmpty()) {
                    return operation.toString();
                }
                return operation.toString() + "(" + generateExpression(operation.getOperands().get(0)) + ")";
                
            case PROJECTION:
                if (operation.getOperands().isEmpty()) {
                    return operation.toString();
                }
                return operation.toString() + "(" + generateExpression(operation.getOperands().get(0)) + ")";
                
            case JOIN:
            case NATURAL_JOIN:
            case CARTESIAN_PRODUCT:
                if (operation.getOperands().size() < 2) {
                    return operation.toString();
                }
                String left = generateExpression(operation.getOperands().get(0));
                String right = generateExpression(operation.getOperands().get(1));
                String joinSymbol = operation.getType() == OperationType.CARTESIAN_PRODUCT ? " × " : " ⋈ ";
                return "(" + left + joinSymbol + right + ")";
                
            case TABLE:
                return operation.getTableName();
                
            default:
                return operation.toString();
        }
    }

    /**
     * Obtém todas as operações em ordem de execução (bottom-up).
     */
    public List<RelationalOperation> getExecutionOrder() {
        List<RelationalOperation> executionOrder = new ArrayList<>();
        if (!operations.isEmpty()) {
            collectOperations(operations.get(0), executionOrder);
        }
        Collections.reverse(executionOrder); // Inverte para obter ordem top-down
        return executionOrder;
    }

    /**
     * Coleta operações recursivamente.
     */
    private void collectOperations(RelationalOperation operation, List<RelationalOperation> order) {
        for (RelationalOperation operand : operation.getOperands()) {
            collectOperations(operand, order);
        }
        order.add(operation);
    }

    @Override
    public String toString() {
        return expression != null ? expression : "Expressão não definida";
    }
}
