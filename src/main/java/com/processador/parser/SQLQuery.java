package com.processador.parser;

import java.util.*;

/**
 * Classe que representa uma consulta SQL parseada.
 * Contém todas as informações extraídas da consulta SQL.
 */
public class SQLQuery {
    private List<String> selectColumns;
    private List<String> fromTables;
    private List<JoinClause> joins;
    private List<WhereCondition> whereConditions;
    private String originalQuery;

    public SQLQuery() {
        this.selectColumns = new ArrayList<>();
        this.fromTables = new ArrayList<>();
        this.joins = new ArrayList<>();
        this.whereConditions = new ArrayList<>();
    }

    public List<String> getSelectColumns() {
        return selectColumns;
    }

    public void setSelectColumns(List<String> selectColumns) {
        this.selectColumns = selectColumns;
    }

    public List<String> getFromTables() {
        return fromTables;
    }

    public void setFromTables(List<String> fromTables) {
        this.fromTables = fromTables;
    }

    public List<JoinClause> getJoins() {
        return joins;
    }

    public void setJoins(List<JoinClause> joins) {
        this.joins = joins;
    }

    public List<WhereCondition> getWhereConditions() {
        return whereConditions;
    }

    public void setWhereConditions(List<WhereCondition> whereConditions) {
        this.whereConditions = whereConditions;
    }

    public String getOriginalQuery() {
        return originalQuery;
    }

    public void setOriginalQuery(String originalQuery) {
        this.originalQuery = originalQuery;
    }

    /**
     * Classe interna que representa uma cláusula JOIN.
     */
    public static class JoinClause {
        private String joinType; // INNER, LEFT, RIGHT, FULL
        private String tableName;
        private String onCondition;

        public JoinClause(String joinType, String tableName, String onCondition) {
            this.joinType = joinType;
            this.tableName = tableName;
            this.onCondition = onCondition;
        }

        public String getJoinType() {
            return joinType;
        }

        public String getTableName() {
            return tableName;
        }

        public String getOnCondition() {
            return onCondition;
        }

        @Override
        public String toString() {
            return joinType + " JOIN " + tableName + " ON " + onCondition;
        }
    }

    /**
     * Classe interna que representa uma condição WHERE.
     */
    public static class WhereCondition {
        private String leftOperand;
        private String operator;
        private String rightOperand;
        private String logicalOperator; // AND, OR

        public WhereCondition(String leftOperand, String operator, String rightOperand) {
            this.leftOperand = leftOperand;
            this.operator = operator;
            this.rightOperand = rightOperand;
        }

        public WhereCondition(String leftOperand, String operator, String rightOperand, String logicalOperator) {
            this.leftOperand = leftOperand;
            this.operator = operator;
            this.rightOperand = rightOperand;
            this.logicalOperator = logicalOperator;
        }

        public String getLeftOperand() {
            return leftOperand;
        }

        public String getOperator() {
            return operator;
        }

        public String getRightOperand() {
            return rightOperand;
        }

        public String getLogicalOperator() {
            return logicalOperator;
        }

        public void setLogicalOperator(String logicalOperator) {
            this.logicalOperator = logicalOperator;
        }

        @Override
        public String toString() {
            return leftOperand + " " + operator + " " + rightOperand;
        }
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("SELECT ").append(String.join(", ", selectColumns));
        sb.append(" FROM ").append(String.join(", ", fromTables));
        
        for (JoinClause join : joins) {
            sb.append(" ").append(join);
        }
        
        if (!whereConditions.isEmpty()) {
            sb.append(" WHERE ");
            for (int i = 0; i < whereConditions.size(); i++) {
                if (i > 0 && whereConditions.get(i).getLogicalOperator() != null) {
                    sb.append(" ").append(whereConditions.get(i).getLogicalOperator()).append(" ");
                }
                sb.append(whereConditions.get(i));
            }
        }
        
        return sb.toString();
    }
}
