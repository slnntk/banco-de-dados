package com.processador.ui;

import com.processador.graph.OperatorGraph;
import com.processador.graph.OperatorNode;
import com.processador.algebra.RelationalAlgebra;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Rectangle2D;
import java.util.*;
import java.util.List;

/**
 * Painel para visualização de grafos de operadores usando Java 2D.
 * Renderiza o grafo como um diagrama visual com nós e arestas.
 */
public class GraphVisualizationPanel extends JPanel {
    private OperatorGraph graph;
    private Map<OperatorNode, Point> nodePositions;
    private static final int NODE_WIDTH = 120;
    private static final int NODE_HEIGHT = 60;
    private static final int LEVEL_SPACING = 150;
    private static final int NODE_SPACING = 200;
    private static final int MARGIN = 50;
    
    // Dimensões calculadas dinamicamente
    private int calculatedWidth = 800;
    private int calculatedHeight = 600;
    
    // Cores para diferentes tipos de operação
    private static final Color TABLE_COLOR = new Color(144, 238, 144);      // Verde claro
    private static final Color SELECTION_COLOR = new Color(255, 182, 193);  // Rosa claro
    private static final Color PROJECTION_COLOR = new Color(173, 216, 230); // Azul claro
    private static final Color JOIN_COLOR = new Color(255, 218, 185);       // Pêssego
    private static final Color CARTESIAN_COLOR = new Color(221, 160, 221);  // Roxo claro
    
    public GraphVisualizationPanel() {
        this.setPreferredSize(new Dimension(800, 600));
        this.setBackground(Color.WHITE);
        this.nodePositions = new HashMap<>();
    }
    
    public void setGraph(OperatorGraph graph) {
        this.graph = graph;
        if (graph != null) {
            calculateNodePositions();
            // Força o recálculo do layout
            revalidate();
        }
        repaint();
    }
    
    /**
     * Calcula as posições dos nós no grafo usando layout hierárquico.
     */
    private void calculateNodePositions() {
        if (graph == null || graph.getRoot() == null) {
            return;
        }
        
        nodePositions.clear();
        
        // Usa BFS para organizar os nós por níveis
        Map<OperatorNode, Integer> levels = new HashMap<>();
        Queue<OperatorNode> queue = new LinkedList<>();
        
        // Começa pela raiz (nível 0)
        queue.offer(graph.getRoot());
        levels.put(graph.getRoot(), 0);
        
        while (!queue.isEmpty()) {
            OperatorNode current = queue.poll();
            int currentLevel = levels.get(current);
            
            for (OperatorNode child : current.getChildren()) {
                if (!levels.containsKey(child)) {
                    levels.put(child, currentLevel + 1);
                    queue.offer(child);
                }
            }
        }
        
        // Organiza nós por nível
        Map<Integer, List<OperatorNode>> nodesByLevel = new HashMap<>();
        for (Map.Entry<OperatorNode, Integer> entry : levels.entrySet()) {
            int level = entry.getValue();
            OperatorNode node = entry.getKey();
            
            nodesByLevel.computeIfAbsent(level, k -> new ArrayList<>()).add(node);
        }
        
        // Calcula posições e dimensões necessárias
        int maxLevel = Collections.max(levels.values());
        int startY = MARGIN;
        
        // Calcula largura máxima necessária
        int maxNodesInLevel = 0;
        for (List<OperatorNode> nodesAtLevel : nodesByLevel.values()) {
            maxNodesInLevel = Math.max(maxNodesInLevel, nodesAtLevel.size());
        }
        
        calculatedWidth = Math.max(800, maxNodesInLevel * NODE_SPACING + 2 * MARGIN);
        calculatedHeight = Math.max(600, (maxLevel + 1) * LEVEL_SPACING + 2 * MARGIN);
        
        for (int level = 0; level <= maxLevel; level++) {
            List<OperatorNode> nodesAtLevel = nodesByLevel.get(level);
            if (nodesAtLevel == null) continue;
            
            int y = startY + level * LEVEL_SPACING;
            int totalWidth = (nodesAtLevel.size() - 1) * NODE_SPACING;
            int startX = (calculatedWidth - totalWidth) / 2;
            
            for (int i = 0; i < nodesAtLevel.size(); i++) {
                OperatorNode node = nodesAtLevel.get(i);
                int x = startX + i * NODE_SPACING;
                nodePositions.put(node, new Point(x, y));
            }
        }
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        
        if (graph == null || nodePositions.isEmpty()) {
            drawEmptyMessage(g);
            return;
        }
        
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        
        // Desenha arestas primeiro (para ficarem atrás dos nós)
        drawEdges(g2d);
        
        // Desenha nós
        drawNodes(g2d);
        
        // Desenha título
        drawTitle(g2d);
    }
    
    private void drawEmptyMessage(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        g2d.setColor(Color.GRAY);
        g2d.setFont(new Font("Arial", Font.ITALIC, 16));
        
        String message = "Nenhum grafo para exibir";
        FontMetrics fm = g2d.getFontMetrics();
        int x = (getWidth() - fm.stringWidth(message)) / 2;
        int y = getHeight() / 2;
        
        g2d.drawString(message, x, y);
    }
    
    private void drawTitle(Graphics2D g2d) {
        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("Arial", Font.BOLD, 18));
        
        String title = "Grafo de Operadores";
        FontMetrics fm = g2d.getFontMetrics();
        int x = (getWidth() - fm.stringWidth(title)) / 2;
        int y = 25;
        
        g2d.drawString(title, x, y);
    }
    
    private void drawEdges(Graphics2D g2d) {
        g2d.setColor(Color.BLACK);
        g2d.setStroke(new BasicStroke(2));
        
        for (OperatorNode node : nodePositions.keySet()) {
            Point nodePos = nodePositions.get(node);
            
            for (OperatorNode child : node.getChildren()) {
                Point childPos = nodePositions.get(child);
                if (childPos != null) {
                    // Desenha linha do centro do nó pai para o centro do nó filho
                    int startX = nodePos.x + NODE_WIDTH / 2;
                    int startY = nodePos.y + NODE_HEIGHT;
                    int endX = childPos.x + NODE_WIDTH / 2;
                    int endY = childPos.y;
                    
                    g2d.drawLine(startX, startY, endX, endY);
                    
                    // Desenha seta
                    drawArrow(g2d, startX, startY, endX, endY);
                }
            }
        }
    }
    
    private void drawArrow(Graphics2D g2d, int x1, int y1, int x2, int y2) {
        // Calcula ângulo da linha
        double angle = Math.atan2(y2 - y1, x2 - x1);
        
        // Tamanho da seta
        int arrowLength = 10;
        int arrowAngle = 30;
        
        // Pontos da seta
        double x3 = x2 - arrowLength * Math.cos(angle - Math.toRadians(arrowAngle));
        double y3 = y2 - arrowLength * Math.sin(angle - Math.toRadians(arrowAngle));
        double x4 = x2 - arrowLength * Math.cos(angle + Math.toRadians(arrowAngle));
        double y4 = y2 - arrowLength * Math.sin(angle + Math.toRadians(arrowAngle));
        
        // Desenha seta
        g2d.drawLine(x2, y2, (int) x3, (int) y3);
        g2d.drawLine(x2, y2, (int) x4, (int) y4);
    }
    
    private void drawNodes(Graphics2D g2d) {
        for (Map.Entry<OperatorNode, Point> entry : nodePositions.entrySet()) {
            OperatorNode node = entry.getKey();
            Point pos = entry.getValue();
            
            // Cor baseada no tipo de operação
            Color nodeColor = getNodeColor(node.getOperationType());
            
            // Desenha nó
            Rectangle2D nodeRect = new Rectangle2D.Double(pos.x, pos.y, NODE_WIDTH, NODE_HEIGHT);
            g2d.setColor(nodeColor);
            g2d.fill(nodeRect);
            
            // Borda
            g2d.setColor(Color.BLACK);
            g2d.setStroke(new BasicStroke(2));
            g2d.draw(nodeRect);
            
            // Texto do nó
            drawNodeText(g2d, node, pos);
        }
    }
    
    private Color getNodeColor(RelationalAlgebra.OperationType type) {
        switch (type) {
            case TABLE:
                return TABLE_COLOR;
            case SELECTION:
                return SELECTION_COLOR;
            case PROJECTION:
                return PROJECTION_COLOR;
            case JOIN:
                return JOIN_COLOR;
            case CARTESIAN_PRODUCT:
                return CARTESIAN_COLOR;
            default:
                return Color.LIGHT_GRAY;
        }
    }
    
    private void drawNodeText(Graphics2D g2d, OperatorNode node, Point pos) {
        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("Arial", Font.BOLD, 12));
        
        // Texto principal (tipo de operação)
        String mainText = getOperationSymbol(node.getOperationType());
        FontMetrics fm = g2d.getFontMetrics();
        int textX = pos.x + (NODE_WIDTH - fm.stringWidth(mainText)) / 2;
        int textY = pos.y + 20;
        g2d.drawString(mainText, textX, textY);
        
        // Texto secundário (descrição)
        g2d.setFont(new Font("Arial", Font.PLAIN, 10));
        fm = g2d.getFontMetrics();
        String descText = truncateText(node.getDetails() != null ? node.getDetails() : "", NODE_WIDTH - 10, fm);
        textX = pos.x + (NODE_WIDTH - fm.stringWidth(descText)) / 2;
        textY = pos.y + 40;
        g2d.drawString(descText, textX, textY);
        
        // Custo (se disponível)
        if (node.getEstimatedCost() > 0) {
            g2d.setFont(new Font("Arial", Font.ITALIC, 9));
            fm = g2d.getFontMetrics();
            String costText = String.format("Custo: %.1f", node.getEstimatedCost());
            textX = pos.x + (NODE_WIDTH - fm.stringWidth(costText)) / 2;
            textY = pos.y + 55;
            g2d.drawString(costText, textX, textY);
        }
    }
    
    private String getOperationSymbol(RelationalAlgebra.OperationType type) {
        switch (type) {
            case TABLE:
                return "Tabela";
            case SELECTION:
                return "σ (Seleção)";
            case PROJECTION:
                return "π (Projeção)";
            case JOIN:
                return "⋈ (Junção)";
            case CARTESIAN_PRODUCT:
                return "× (Produto)";
            default:
                return "Operação";
        }
    }
    
    private String truncateText(String text, int maxWidth, FontMetrics fm) {
        if (fm.stringWidth(text) <= maxWidth) {
            return text;
        }
        
        String truncated = text;
        while (fm.stringWidth(truncated + "...") > maxWidth && truncated.length() > 0) {
            truncated = truncated.substring(0, truncated.length() - 1);
        }
        
        return truncated + "...";
    }
    
    @Override
    public Dimension getPreferredSize() {
        return new Dimension(calculatedWidth, calculatedHeight);
    }
    
    @Override
    public Dimension getMinimumSize() {
        return new Dimension(400, 300);
    }
    
    @Override
    public Dimension getMaximumSize() {
        return new Dimension(calculatedWidth, calculatedHeight);
    }
}