package com.processador.graph;

import com.processador.algebra.RelationalAlgebra.OperationType;
import java.util.*;

/**
 * Classe que representa um nó no grafo de operadores.
 * Cada nó representa uma operação de álgebra relacional.
 */
public class OperatorNode {
    private String id;
    private OperationType operationType;
    private String label;
    private String details;
    private List<OperatorNode> children;
    private List<OperatorNode> parents;
    private int level;
    private boolean isOptimized;
    private double estimatedCost;

    public OperatorNode(String id, OperationType operationType) {
        this.id = id;
        this.operationType = operationType;
        this.children = new ArrayList<>();
        this.parents = new ArrayList<>();
        this.level = 0;
        this.isOptimized = false;
        this.estimatedCost = 0.0;
        generateLabel();
    }

    public String getId() {
        return id;
    }

    public OperationType getOperationType() {
        return operationType;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    public List<OperatorNode> getChildren() {
        return children;
    }

    public List<OperatorNode> getParents() {
        return parents;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public boolean isOptimized() {
        return isOptimized;
    }

    public void setOptimized(boolean optimized) {
        isOptimized = optimized;
    }

    public double getEstimatedCost() {
        return estimatedCost;
    }

    public void setEstimatedCost(double estimatedCost) {
        this.estimatedCost = estimatedCost;
    }

    /**
     * Adiciona um nó filho.
     */
    public void addChild(OperatorNode child) {
        if (!children.contains(child)) {
            children.add(child);
            child.addParent(this);
        }
    }

    /**
     * Adiciona um nó pai.
     */
    public void addParent(OperatorNode parent) {
        if (!parents.contains(parent)) {
            parents.add(parent);
        }
    }

    /**
     * Remove um nó filho.
     */
    public void removeChild(OperatorNode child) {
        children.remove(child);
        child.removeParent(this);
    }

    /**
     * Remove um nó pai.
     */
    public void removeParent(OperatorNode parent) {
        parents.remove(parent);
    }

    /**
     * Verifica se é um nó folha (sem filhos).
     */
    public boolean isLeaf() {
        return children.isEmpty();
    }

    /**
     * Verifica se é um nó raiz (sem pais).
     */
    public boolean isRoot() {
        return parents.isEmpty();
    }

    /**
     * Gera o rótulo do nó baseado no tipo de operação.
     */
    private void generateLabel() {
        switch (operationType) {
            case SELECTION:
                this.label = "σ";
                break;
            case PROJECTION:
                this.label = "π";
                break;
            case JOIN:
                this.label = "⋈";
                break;
            case NATURAL_JOIN:
                this.label = "⋈";
                break;
            case CARTESIAN_PRODUCT:
                this.label = "×";
                break;
            case TABLE:
                this.label = "T";
                break;
            default:
                this.label = operationType.toString();
        }
    }

    /**
     * Obtém a descrição completa do nó.
     */
    public String getFullDescription() {
        StringBuilder sb = new StringBuilder();
        sb.append(label);
        
        if (details != null && !details.isEmpty()) {
            sb.append("(").append(details).append(")");
        }
        
        if (isOptimized) {
            sb.append(" [OTIMIZADO]");
        }
        
        return sb.toString();
    }

    /**
     * Calcula o custo estimado da operação.
     */
    public void calculateCost() {
        switch (operationType) {
            case TABLE:
                estimatedCost = 1.0; // Custo base para acesso à tabela
                break;
            case SELECTION:
                estimatedCost = 0.1; // Custo baixo para seleção
                break;
            case PROJECTION:
                estimatedCost = 0.05; // Custo muito baixo para projeção
                break;
            case JOIN:
                estimatedCost = 10.0; // Custo alto para JOIN
                break;
            case NATURAL_JOIN:
                estimatedCost = 8.0; // Custo alto para natural join
                break;
            case CARTESIAN_PRODUCT:
                estimatedCost = 100.0; // Custo muito alto para produto cartesiano
                break;
            default:
                estimatedCost = 1.0;
        }
    }

    @Override
    public String toString() {
        return getFullDescription();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        OperatorNode that = (OperatorNode) obj;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
