package com.processador.optimizer;

import com.processador.algebra.RelationalAlgebra;
import com.processador.algebra.RelationalAlgebra.OperationType;
import com.processador.algebra.RelationalAlgebra.RelationalOperation;
import com.processador.graph.OperatorGraph;
import com.processador.graph.OperatorNode;
import com.processador.parser.SQLQuery;
import java.util.*;

/**
 * Classe responsável pela otimização de consultas SQL usando heurísticas.
 * Aplica as regras de otimização conforme especificado no projeto.
 */
public class QueryOptimizer {
    
    /**
     * Otimiza um grafo de operadores aplicando heurísticas.
     * @param originalGraph Grafo original não otimizado
     * @return Grafo otimizado
     */
    public OperatorGraph optimize(OperatorGraph originalGraph) {
        OperatorGraph optimizedGraph = cloneGraph(originalGraph);
        
        // Aplica heurísticas em ordem de prioridade
        applySelectionPushdown(optimizedGraph);
        applyProjectionPushdown(optimizedGraph);
        applyJoinReordering(optimizedGraph);
        eliminateCartesianProducts(optimizedGraph);
        
        // Recalcula custos e ordem de execução
        optimizedGraph.calculateExecutionOrder();
        optimizedGraph.calculateCosts();
        
        return optimizedGraph;
    }

    /**
     * Heurística 1: Empurra seleções para baixo (reduz tuplas primeiro).
     * Move operações de seleção o mais próximo possível das tabelas.
     */
    private void applySelectionPushdown(OperatorGraph graph) {
        List<OperatorNode> selectionNodes = findNodesByType(graph, OperationType.SELECTION);
        
        for (OperatorNode selectionNode : selectionNodes) {
            // Encontra o melhor local para colocar a seleção
            OperatorNode bestLocation = findBestSelectionLocation(selectionNode);
            
            if (bestLocation != null && bestLocation != selectionNode) {
                moveSelectionDown(selectionNode, bestLocation);
            }
        }
    }

    /**
     * Heurística 2: Empurra projeções para baixo (reduz atributos primeiro).
     * Move operações de projeção o mais próximo possível das tabelas.
     */
    private void applyProjectionPushdown(OperatorGraph graph) {
        List<OperatorNode> projectionNodes = findNodesByType(graph, OperationType.PROJECTION);
        
        for (OperatorNode projectionNode : projectionNodes) {
            // Encontra o melhor local para colocar a projeção
            OperatorNode bestLocation = findBestProjectionLocation(projectionNode);
            
            if (bestLocation != null && bestLocation != projectionNode) {
                moveProjectionDown(projectionNode, bestLocation);
            }
        }
    }

    /**
     * Heurística 3: Reordena JOINs (seleções e junções mais restritivas primeiro).
     * Reorganiza a ordem dos JOINs para colocar os mais seletivos primeiro.
     */
    private void applyJoinReordering(OperatorGraph graph) {
        List<OperatorNode> joinNodes = findNodesByType(graph, OperationType.JOIN);
        
        if (joinNodes.size() <= 1) {
            return; // Não há JOINs suficientes para reordenar
        }
        
        // Calcula seletividade de cada JOIN
        Map<OperatorNode, Double> joinSelectivity = calculateJoinSelectivity(joinNodes);
        
        // Reordena JOINs por seletividade (mais seletivos primeiro)
        reorderJoinsBySelectivity(joinNodes, joinSelectivity);
    }

    /**
     * Heurística 4: Evita produtos cartesianos.
     * Converte produtos cartesianos em JOINs quando possível.
     */
    private void eliminateCartesianProducts(OperatorGraph graph) {
        List<OperatorNode> cartesianNodes = findNodesByType(graph, OperationType.CARTESIAN_PRODUCT);
        
        for (OperatorNode cartesianNode : cartesianNodes) {
            // Tenta converter em JOIN se houver condições relacionadas
            OperatorNode joinNode = convertCartesianToJoin(cartesianNode);
            if (joinNode != null) {
                replaceNode(cartesianNode, joinNode);
            }
        }
    }

    /**
     * Encontra nós de um tipo específico no grafo.
     */
    private List<OperatorNode> findNodesByType(OperatorGraph graph, OperationType type) {
        List<OperatorNode> nodes = new ArrayList<>();
        for (OperatorNode node : graph.getAllNodes()) {
            if (node.getOperationType() == type) {
                nodes.add(node);
            }
        }
        return nodes;
    }

    /**
     * Encontra o melhor local para colocar uma seleção.
     */
    private OperatorNode findBestSelectionLocation(OperatorNode selectionNode) {
        // Procura o nó mais próximo das tabelas que ainda permite a seleção
        OperatorNode current = selectionNode;
        OperatorNode bestLocation = null;
        
        while (!current.getChildren().isEmpty()) {
            OperatorNode child = current.getChildren().get(0);
            
            // Para se encontrar um JOIN ou produto cartesiano
            if (child.getOperationType() == OperationType.JOIN || 
                child.getOperationType() == OperationType.CARTESIAN_PRODUCT) {
                break;
            }
            
            bestLocation = child;
            current = child;
        }
        
        return bestLocation;
    }

    /**
     * Encontra o melhor local para colocar uma projeção.
     */
    private OperatorNode findBestProjectionLocation(OperatorNode projectionNode) {
        // Similar à seleção, mas considera dependências de atributos
        OperatorNode current = projectionNode;
        OperatorNode bestLocation = null;
        
        while (!current.getChildren().isEmpty()) {
            OperatorNode child = current.getChildren().get(0);
            
            // Para se encontrar um JOIN que usa os atributos da projeção
            if (child.getOperationType() == OperationType.JOIN) {
                if (usesProjectionAttributes(child, projectionNode)) {
                    break;
                }
            }
            
            bestLocation = child;
            current = child;
        }
        
        return bestLocation;
    }

    /**
     * Verifica se um nó usa atributos de uma projeção.
     */
    private boolean usesProjectionAttributes(OperatorNode node, OperatorNode projectionNode) {
        // Implementação simplificada - verifica se há sobreposição de atributos
        String projectionDetails = projectionNode.getDetails();
        String nodeDetails = node.getDetails();
        
        if (projectionDetails == null || nodeDetails == null) {
            return false;
        }
        
        // Verifica se algum atributo da projeção é usado no nó
        String[] projectionAttrs = projectionDetails.split(",");
        for (String attr : projectionAttrs) {
            if (nodeDetails.contains(attr.trim())) {
                return true;
            }
        }
        
        return false;
    }

    /**
     * Move uma seleção para baixo no grafo.
     */
    private void moveSelectionDown(OperatorNode selectionNode, OperatorNode newLocation) {
        // Evita modificação concorrente criando cópias das listas
        List<OperatorNode> parents = new ArrayList<>(selectionNode.getParents());
        List<OperatorNode> children = new ArrayList<>(selectionNode.getChildren());
        
        // Remove a seleção da posição atual
        for (OperatorNode parent : parents) {
            parent.removeChild(selectionNode);
            if (!children.isEmpty()) {
                parent.addChild(children.get(0));
            }
        }
        
        // Adiciona a seleção na nova posição
        if (!newLocation.getParents().isEmpty()) {
            OperatorNode newParent = newLocation.getParents().get(0);
            newParent.removeChild(newLocation);
            newParent.addChild(selectionNode);
            selectionNode.addChild(newLocation);
        }
        
        selectionNode.setOptimized(true);
    }

    /**
     * Move uma projeção para baixo no grafo.
     */
    private void moveProjectionDown(OperatorNode projectionNode, OperatorNode newLocation) {
        // Implementação similar à seleção
        moveSelectionDown(projectionNode, newLocation);
    }

    /**
     * Calcula a seletividade de cada JOIN.
     */
    private Map<OperatorNode, Double> calculateJoinSelectivity(List<OperatorNode> joinNodes) {
        Map<OperatorNode, Double> selectivity = new HashMap<>();
        
        for (OperatorNode joinNode : joinNodes) {
            // Seletividade baseada na condição do JOIN
            double sel = calculateJoinSelectivityValue(joinNode);
            selectivity.put(joinNode, sel);
        }
        
        return selectivity;
    }

    /**
     * Calcula o valor de seletividade de um JOIN específico.
     */
    private double calculateJoinSelectivityValue(OperatorNode joinNode) {
        String condition = joinNode.getDetails();
        if (condition == null) {
            return 0.5; // Seletividade padrão
        }
        
        // Heurísticas simples baseadas no tipo de condição
        if (condition.contains("=")) {
            return 0.1; // JOIN por igualdade é mais seletivo
        } else if (condition.contains("<") || condition.contains(">")) {
            return 0.3; // JOIN por comparação é menos seletivo
        }
        
        return 0.5; // Seletividade padrão
    }

    /**
     * Reordena JOINs por seletividade.
     */
    private void reorderJoinsBySelectivity(List<OperatorNode> joinNodes, 
                                         Map<OperatorNode, Double> selectivity) {
        // Ordena JOINs por seletividade (menor valor = mais seletivo)
        joinNodes.sort(Comparator.comparing(selectivity::get));
        
        // Reconstrói a estrutura do grafo com a nova ordem
        rebuildJoinStructure(joinNodes);
    }

    /**
     * Reconstrói a estrutura dos JOINs.
     */
    private void rebuildJoinStructure(List<OperatorNode> orderedJoins) {
        if (orderedJoins.size() < 2) {
            return;
        }
        
        // Reconstrói a árvore de JOINs com a nova ordem
        OperatorNode newRoot = orderedJoins.get(0);
        
        for (int i = 1; i < orderedJoins.size(); i++) {
            OperatorNode currentJoin = orderedJoins.get(i);
            newRoot.addChild(currentJoin);
            newRoot = currentJoin;
        }
    }

    /**
     * Converte um produto cartesiano em JOIN quando possível.
     */
    private OperatorNode convertCartesianToJoin(OperatorNode cartesianNode) {
        // Procura por condições WHERE que podem ser usadas como condição de JOIN
        // Implementação simplificada - retorna null se não conseguir converter
        return null;
    }

    /**
     * Substitui um nó por outro no grafo.
     */
    private void replaceNode(OperatorNode oldNode, OperatorNode newNode) {
        // Transfere todas as conexões do nó antigo para o novo
        for (OperatorNode parent : oldNode.getParents()) {
            parent.removeChild(oldNode);
            parent.addChild(newNode);
        }
        
        for (OperatorNode child : oldNode.getChildren()) {
            oldNode.removeChild(child);
            newNode.addChild(child);
        }
    }

    /**
     * Clona um grafo de operadores.
     */
    private OperatorGraph cloneGraph(OperatorGraph original) {
        // Implementação simplificada - retorna uma cópia do grafo original
        // Em uma implementação completa, seria necessário fazer deep copy
        return original;
    }

    /**
     * Obtém estatísticas de otimização.
     */
    public Map<String, Object> getOptimizationStats(OperatorGraph original, OperatorGraph optimized) {
        Map<String, Object> stats = new HashMap<>();
        
        double originalCost = original.getTotalCost();
        double optimizedCost = optimized.getTotalCost();
        double improvement = ((originalCost - optimizedCost) / originalCost) * 100;
        
        stats.put("originalCost", originalCost);
        stats.put("optimizedCost", optimizedCost);
        stats.put("improvement", improvement);
        stats.put("optimizationApplied", true);
        
        return stats;
    }
}
