package com.processador.graph;

import com.processador.algebra.RelationalAlgebra;
import com.processador.algebra.RelationalAlgebra.OperationType;
import com.processador.algebra.RelationalAlgebra.RelationalOperation;
import java.util.*;

/**
 * Classe que representa o grafo de operadores.
 * Constrói e gerencia o grafo a partir de uma expressão de álgebra relacional.
 */
public class OperatorGraph {
    private Map<String, OperatorNode> nodes;
    private OperatorNode root;
    private List<OperatorNode> leaves;
    private List<OperatorNode> executionOrder;

    public OperatorGraph() {
        this.nodes = new HashMap<>();
        this.leaves = new ArrayList<>();
        this.executionOrder = new ArrayList<>();
    }

    /**
     * Constrói o grafo a partir de uma expressão de álgebra relacional.
     * @param algebra Expressão de álgebra relacional
     */
    public void buildFromAlgebra(RelationalAlgebra algebra) {
        nodes.clear();
        leaves.clear();
        executionOrder.clear();
        
        if (algebra.getOperations().isEmpty()) {
            return;
        }

        // Constrói o grafo recursivamente a partir da operação raiz
        RelationalOperation rootOperation = algebra.getOperations().get(0);
        this.root = buildNodeFromOperation(rootOperation, 0);
        
        // Identifica as folhas (tabelas)
        identifyLeaves();
        
        // Calcula a ordem de execução
        calculateExecutionOrder();
        
        // Calcula custos
        calculateCosts();
    }

    /**
     * Constrói um nó do grafo a partir de uma operação de álgebra relacional.
     */
    private OperatorNode buildNodeFromOperation(RelationalOperation operation, int level) {
        String nodeId = generateNodeId(operation);
        OperatorNode node = new OperatorNode(nodeId, operation.getType());
        node.setLevel(level);
        
        // Define detalhes específicos da operação
        setNodeDetails(node, operation);
        
        nodes.put(nodeId, node);
        
        // Processa operandos (filhos)
        for (RelationalOperation operand : operation.getOperands()) {
            OperatorNode childNode = buildNodeFromOperation(operand, level + 1);
            node.addChild(childNode);
        }
        
        return node;
    }

    /**
     * Gera um ID único para o nó.
     */
    private String generateNodeId(RelationalOperation operation) {
        return operation.getType().toString() + "_" + System.nanoTime() % 10000;
    }

    /**
     * Define os detalhes específicos de cada nó.
     */
    private void setNodeDetails(OperatorNode node, RelationalOperation operation) {
        switch (operation.getType()) {
            case TABLE:
                node.setDetails(operation.getTableName());
                break;
            case SELECTION:
                node.setDetails(operation.getCondition());
                break;
            case PROJECTION:
                node.setDetails(String.join(", ", operation.getAttributes()));
                break;
            case JOIN:
            case NATURAL_JOIN:
                node.setDetails(operation.getCondition());
                break;
            case CARTESIAN_PRODUCT:
                node.setDetails("Produto Cartesiano");
                break;
        }
    }

    /**
     * Identifica os nós folha (tabelas).
     */
    private void identifyLeaves() {
        for (OperatorNode node : nodes.values()) {
            if (node.isLeaf()) {
                leaves.add(node);
            }
        }
    }

    /**
     * Calcula a ordem de execução (bottom-up traversal).
     */
    public void calculateExecutionOrder() {
        if (root == null) {
            return;
        }
        
        Set<OperatorNode> visited = new HashSet<>();
        executionOrder.clear();
        
        // Traversal bottom-up (pós-ordem)
        postOrderTraversal(root, visited);
        
        // Mantém ordem bottom-up (tabelas primeiro, projeção por último)
        // Collections.reverse(executionOrder);
    }

    /**
     * Traversal pós-ordem do grafo.
     */
    private void postOrderTraversal(OperatorNode node, Set<OperatorNode> visited) {
        if (visited.contains(node)) {
            return;
        }
        
        visited.add(node);
        
        // Visita filhos primeiro
        for (OperatorNode child : node.getChildren()) {
            postOrderTraversal(child, visited);
        }
        
        // Adiciona o nó atual
        executionOrder.add(node);
    }

    /**
     * Calcula custos estimados para cada operação.
     */
    public void calculateCosts() {
        for (OperatorNode node : nodes.values()) {
            node.calculateCost();
        }
    }

    /**
     * Obtém o nó raiz do grafo.
     */
    public OperatorNode getRoot() {
        return root;
    }

    /**
     * Obtém todos os nós folha.
     */
    public List<OperatorNode> getLeaves() {
        return leaves;
    }

    /**
     * Obtém a ordem de execução.
     */
    public List<OperatorNode> getExecutionOrder() {
        return executionOrder;
    }

    /**
     * Obtém todos os nós do grafo.
     */
    public Collection<OperatorNode> getAllNodes() {
        return nodes.values();
    }

    /**
     * Obtém um nó por ID.
     */
    public OperatorNode getNode(String id) {
        return nodes.get(id);
    }

    /**
     * Obtém o custo total estimado do grafo.
     */
    public double getTotalCost() {
        return nodes.values().stream()
                .mapToDouble(OperatorNode::getEstimatedCost)
                .sum();
    }

    /**
     * Obtém a representação textual do grafo.
     */
    public String getGraphRepresentation() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== GRAFO DE OPERADORES ===\n");
        sb.append("Custo Total Estimado: ").append(getTotalCost()).append("\n\n");
        
        sb.append("Ordem de Execução:\n");
        for (int i = 0; i < executionOrder.size(); i++) {
            OperatorNode node = executionOrder.get(i);
            sb.append((i + 1)).append(". ").append(node.getFullDescription())
              .append(" (Nível: ").append(node.getLevel()).append(")\n");
        }
        
        sb.append("\nEstrutura do Grafo:\n");
        printGraphStructure(root, sb, 0);
        
        return sb.toString();
    }

    /**
     * Imprime a estrutura do grafo recursivamente.
     */
    private void printGraphStructure(OperatorNode node, StringBuilder sb, int depth) {
        if (node == null) {
            return;
        }
        
        // Evita recursão infinita limitando a profundidade
        if (depth > 10) {
            for (int i = 0; i < depth; i++) {
                sb.append("  ");
            }
            sb.append("└─ [Profundidade máxima atingida]\n");
            return;
        }
        
        // Indentação baseada na profundidade
        for (int i = 0; i < depth; i++) {
            sb.append("  ");
        }
        
        sb.append("└─ ").append(node.getFullDescription()).append("\n");
        
        // Imprime filhos
        for (OperatorNode child : node.getChildren()) {
            printGraphStructure(child, sb, depth + 1);
        }
    }

    /**
     * Obtém estatísticas do grafo.
     */
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalNodes", nodes.size());
        stats.put("totalLeaves", leaves.size());
        stats.put("totalCost", getTotalCost());
        stats.put("maxDepth", getMaxDepth());
        
        // Conta operações por tipo
        Map<OperationType, Integer> operationCounts = new HashMap<>();
        for (OperatorNode node : nodes.values()) {
            operationCounts.merge(node.getOperationType(), 1, Integer::sum);
        }
        stats.put("operationCounts", operationCounts);
        
        return stats;
    }

    /**
     * Obtém a profundidade máxima do grafo.
     */
    private int getMaxDepth() {
        return nodes.values().stream()
                .mapToInt(OperatorNode::getLevel)
                .max()
                .orElse(0);
    }

    @Override
    public String toString() {
        return getGraphRepresentation();
    }
}
