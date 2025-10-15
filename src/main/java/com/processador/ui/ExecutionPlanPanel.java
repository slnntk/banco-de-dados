package com.processador.ui;

import com.processador.graph.OperatorGraph;
import com.processador.graph.OperatorNode;
import com.processador.algebra.RelationalAlgebra;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Rectangle2D;
import java.util.List;

/**
 * Painel para visualização do plano de execução em formato de fluxograma.
 * Mostra a ordem de execução das operações de forma sequencial.
 */
public class ExecutionPlanPanel extends JPanel {
    private OperatorGraph graph;
    private static final int STEP_WIDTH = 200;
    private static final int STEP_HEIGHT = 80;
    private static final int STEP_SPACING = 120;
    private static final int ARROW_LENGTH = 50;
    private static final int MARGIN = 50;
    
    // Dimensões calculadas dinamicamente
    private int calculatedWidth = 800;
    private int calculatedHeight = 400;
    
    // Cores para diferentes tipos de operação
    private static final Color TABLE_COLOR = new Color(144, 238, 144);      // Verde claro
    private static final Color SELECTION_COLOR = new Color(255, 182, 193);  // Rosa claro
    private static final Color PROJECTION_COLOR = new Color(173, 216, 230); // Azul claro
    private static final Color JOIN_COLOR = new Color(255, 218, 185);       // Pêssego
    private static final Color CARTESIAN_COLOR = new Color(221, 160, 221);  // Roxo claro
    
    public ExecutionPlanPanel() {
        this.setPreferredSize(new Dimension(800, 400));
        this.setBackground(Color.WHITE);
    }
    
    public void setGraph(OperatorGraph graph) {
        this.graph = graph;
        if (graph != null) {
            // Força o recálculo do layout
            revalidate();
        }
        repaint();
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        
        if (graph == null || graph.getExecutionOrder() == null || graph.getExecutionOrder().isEmpty()) {
            drawEmptyMessage(g);
            return;
        }
        
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        
        // Desenha título
        drawTitle(g2d);
        
        // Desenha plano de execução
        drawExecutionPlan(g2d);
    }
    
    private void drawEmptyMessage(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        g2d.setColor(Color.GRAY);
        g2d.setFont(new Font("Arial", Font.ITALIC, 16));
        
        String message = "Nenhum plano de execução para exibir";
        FontMetrics fm = g2d.getFontMetrics();
        int x = (getWidth() - fm.stringWidth(message)) / 2;
        int y = getHeight() / 2;
        
        g2d.drawString(message, x, y);
    }
    
    private void drawTitle(Graphics2D g2d) {
        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("Arial", Font.BOLD, 18));
        
        String title = "Plano de Execução";
        FontMetrics fm = g2d.getFontMetrics();
        int x = (getWidth() - fm.stringWidth(title)) / 2;
        int y = 25;
        
        g2d.drawString(title, x, y);
    }
    
    private void drawExecutionPlan(Graphics2D g2d) {
        List<OperatorNode> executionOrder = graph.getExecutionOrder();
        
        // Calcula dimensões necessárias
        int totalWidth = executionOrder.size() * (STEP_WIDTH + ARROW_LENGTH) - ARROW_LENGTH;
        calculatedWidth = Math.max(800, totalWidth + 2 * MARGIN);
        calculatedHeight = Math.max(400, STEP_HEIGHT + 2 * MARGIN + 60); // 60 para o título
        
        int startY = 60;
        int startX = (calculatedWidth - totalWidth) / 2;
        
        for (int i = 0; i < executionOrder.size(); i++) {
            OperatorNode node = executionOrder.get(i);
            int x = startX + i * (STEP_WIDTH + ARROW_LENGTH);
            int y = startY;
            
            // Desenha passo
            drawExecutionStep(g2d, node, x, y, i + 1);
            
            // Desenha seta para o próximo passo (exceto no último)
            if (i < executionOrder.size() - 1) {
                drawArrow(g2d, x + STEP_WIDTH, y + STEP_HEIGHT / 2, x + STEP_WIDTH + ARROW_LENGTH, y + STEP_HEIGHT / 2);
            }
        }
    }
    
    private void drawExecutionStep(Graphics2D g2d, OperatorNode node, int x, int y, int stepNumber) {
        // Cor baseada no tipo de operação
        Color stepColor = getNodeColor(node.getOperationType());
        
        // Desenha retângulo do passo
        Rectangle2D stepRect = new Rectangle2D.Double(x, y, STEP_WIDTH, STEP_HEIGHT);
        g2d.setColor(stepColor);
        g2d.fill(stepRect);
        
        // Borda
        g2d.setColor(Color.BLACK);
        g2d.setStroke(new BasicStroke(2));
        g2d.draw(stepRect);
        
        // Número do passo
        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("Arial", Font.BOLD, 14));
        FontMetrics fm = g2d.getFontMetrics();
        String stepText = "Passo " + stepNumber;
        int textX = x + (STEP_WIDTH - fm.stringWidth(stepText)) / 2;
        int textY = y + 20;
        g2d.drawString(stepText, textX, textY);
        
        // Tipo de operação
        g2d.setFont(new Font("Arial", Font.BOLD, 12));
        fm = g2d.getFontMetrics();
        String operationText = getOperationSymbol(node.getOperationType());
        textX = x + (STEP_WIDTH - fm.stringWidth(operationText)) / 2;
        textY = y + 40;
        g2d.drawString(operationText, textX, textY);
        
        // Descrição (truncada)
        g2d.setFont(new Font("Arial", Font.PLAIN, 10));
        fm = g2d.getFontMetrics();
        String descText = truncateText(node.getDetails() != null ? node.getDetails() : "", STEP_WIDTH - 10, fm);
        textX = x + (STEP_WIDTH - fm.stringWidth(descText)) / 2;
        textY = y + 60;
        g2d.drawString(descText, textX, textY);
        
        // Custo (se disponível)
        if (node.getEstimatedCost() > 0) {
            g2d.setFont(new Font("Arial", Font.ITALIC, 9));
            fm = g2d.getFontMetrics();
            String costText = String.format("Custo: %.1f", node.getEstimatedCost());
            textX = x + (STEP_WIDTH - fm.stringWidth(costText)) / 2;
            textY = y + 75;
            g2d.drawString(costText, textX, textY);
        }
    }
    
    private void drawArrow(Graphics2D g2d, int x1, int y1, int x2, int y2) {
        g2d.setColor(Color.BLACK);
        g2d.setStroke(new BasicStroke(2));
        
        // Linha principal
        g2d.drawLine(x1, y1, x2, y2);
        
        // Seta
        int arrowSize = 8;
        int arrowAngle = 30;
        
        // Calcula ângulo da linha
        double angle = Math.atan2(y2 - y1, x2 - x1);
        
        // Pontos da seta
        double x3 = x2 - arrowSize * Math.cos(angle - Math.toRadians(arrowAngle));
        double y3 = y2 - arrowSize * Math.sin(angle - Math.toRadians(arrowAngle));
        double x4 = x2 - arrowSize * Math.cos(angle + Math.toRadians(arrowAngle));
        double y4 = y2 - arrowSize * Math.sin(angle + Math.toRadians(arrowAngle));
        
        // Desenha seta
        g2d.drawLine(x2, y2, (int) x3, (int) y3);
        g2d.drawLine(x2, y2, (int) x4, (int) y4);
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
        return new Dimension(400, 200);
    }
    
    @Override
    public Dimension getMaximumSize() {
        return new Dimension(calculatedWidth, calculatedHeight);
    }
}
