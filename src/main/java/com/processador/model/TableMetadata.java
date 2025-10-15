package com.processador.model;

import java.util.*;

/**
 * Classe que representa os metadados de uma tabela do banco de dados.
 * Contém informações sobre o nome da tabela e seus atributos.
 */
public class TableMetadata {
    private String tableName;
    private Set<String> attributes;
    private Set<String> primaryKeys;
    private Map<String, String> foreignKeys; // atributo -> tabela referenciada

    public TableMetadata(String tableName) {
        this.tableName = tableName;
        this.attributes = new HashSet<>();
        this.primaryKeys = new HashSet<>();
        this.foreignKeys = new HashMap<>();
    }

    public String getTableName() {
        return tableName;
    }

    public Set<String> getAttributes() {
        return attributes;
    }

    public Set<String> getPrimaryKeys() {
        return primaryKeys;
    }

    public Map<String, String> getForeignKeys() {
        return foreignKeys;
    }

    public void addAttribute(String attribute) {
        attributes.add(attribute);
    }

    public void addPrimaryKey(String attribute) {
        primaryKeys.add(attribute);
        attributes.add(attribute);
    }

    public void addForeignKey(String attribute, String referencedTable) {
        foreignKeys.put(attribute, referencedTable);
        attributes.add(attribute);
    }

    public boolean hasAttribute(String attribute) {
        return attributes.contains(attribute);
    }

    @Override
    public String toString() {
        return "TableMetadata{" +
                "tableName='" + tableName + '\'' +
                ", attributes=" + attributes +
                '}';
    }
}
