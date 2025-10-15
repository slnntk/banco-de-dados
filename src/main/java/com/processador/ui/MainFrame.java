package com.processador.ui;

import com.processador.algebra.RelationalAlgebra;
import com.processador.graph.OperatorGraph;
import com.processador.model.DatabaseSchema;
import com.processador.optimizer.QueryOptimizer;
import com.processador.parser.SQLParser;
import com.processador.parser.SQLQuery;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Interface gráfica principal do Processador de Consultas SQL.
 * Implementa todas as funcionalidades solicitadas no projeto.
 */
public class MainFrame extends JFrame {
    private DatabaseSchema schema;
    private SQLParser parser;
    private QueryOptimizer optimizer;
    
    // Componentes da interface
    private JTextArea sqlInputArea;
    private JTextArea algebraOutputArea;
    private JTextArea graphOutputArea;
    private JTextArea executionPlanArea;
    private JTextArea optimizationStatsArea;
    
    // Painéis de visualização gráfica
    private GraphVisualizationPanel graphVisualizationPanel;
    private ExecutionPlanPanel executionPlanPanel;
    private JButton processButton;
    private JButton clearButton;
    private JLabel statusLabel;
    
    // Resultados do processamento
    private SQLQuery currentQuery;
    private RelationalAlgebra currentAlgebra;
    private OperatorGraph originalGraph;
    private OperatorGraph optimizedGraph;

    public MainFrame() {
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        initializeSystem();
    }

    /**
     * Inicializa os componentes da interface.
     */
    private void initializeComponents() {
        setTitle("Processador de Consultas SQL - HU1 a HU5");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);

        // Área de entrada SQL
        sqlInputArea = new JTextArea(8, 50);
        sqlInputArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        sqlInputArea.setBorder(new TitledBorder("HU1 - Entrada da Consulta SQL"));
        
        // Área de saída da álgebra relacional
        algebraOutputArea = new JTextArea(6, 50);
        algebraOutputArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        algebraOutputArea.setEditable(false);
        algebraOutputArea.setBorder(new TitledBorder("HU2 - Álgebra Relacional"));
        
        // Área de saída do grafo de operadores
        graphOutputArea = new JTextArea(8, 50);
        graphOutputArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
        graphOutputArea.setEditable(false);
        graphOutputArea.setBorder(new TitledBorder("HU3 - Grafo de Operadores"));
        
        // Área do plano de execução
        executionPlanArea = new JTextArea(6, 50);
        executionPlanArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        executionPlanArea.setEditable(false);
        executionPlanArea.setBorder(new TitledBorder("HU5 - Plano de Execução (Texto)"));
        
        // Painéis de visualização gráfica
        graphVisualizationPanel = new GraphVisualizationPanel();
        graphVisualizationPanel.setBorder(new TitledBorder("HU3 - Grafo de Operadores (Visual)"));
        
        executionPlanPanel = new ExecutionPlanPanel();
        executionPlanPanel.setBorder(new TitledBorder("HU5 - Plano de Execução (Visual)"));
        
        // Área de estatísticas de otimização
        optimizationStatsArea = new JTextArea(4, 50);
        optimizationStatsArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
        optimizationStatsArea.setEditable(false);
        optimizationStatsArea.setBorder(new TitledBorder("HU4 - Estatísticas de Otimização"));
        
        // Botões
        processButton = new JButton("Processar Consulta");
        processButton.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        processButton.setBackground(new Color(70, 130, 180));
        processButton.setForeground(Color.WHITE);
        
        clearButton = new JButton("Limpar");
        clearButton.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        
        // Label de status
        statusLabel = new JLabel("Pronto para processar consulta SQL");
        statusLabel.setFont(new Font(Font.SANS_SERIF, Font.ITALIC, 11));
        statusLabel.setForeground(Color.BLUE);
    }

    /**
     * Configura o layout da interface.
     */
    private void setupLayout() {
        setLayout(new BorderLayout());
        
        // Painel principal com scroll
        JScrollPane mainScrollPane = new JScrollPane();
        mainScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        mainScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        
        // Painel de conteúdo
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Painel de entrada SQL
        JPanel sqlPanel = new JPanel(new BorderLayout());
        sqlPanel.add(new JScrollPane(sqlInputArea), BorderLayout.CENTER);
        sqlPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));
        contentPanel.add(sqlPanel);
        
        // Painel de botões
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(processButton);
        buttonPanel.add(clearButton);
        contentPanel.add(buttonPanel);
        
        // Painel de resultados com abas
        JTabbedPane resultsTabbedPane = new JTabbedPane();
        
        // Aba 1: Álgebra Relacional
        JPanel algebraPanel = new JPanel(new BorderLayout());
        algebraPanel.add(new JScrollPane(algebraOutputArea), BorderLayout.CENTER);
        resultsTabbedPane.addTab("HU2 - Álgebra Relacional", algebraPanel);
        
        // Aba 2: Grafo de Operadores (Texto)
        JPanel graphTextPanel = new JPanel(new BorderLayout());
        graphTextPanel.add(new JScrollPane(graphOutputArea), BorderLayout.CENTER);
        resultsTabbedPane.addTab("HU3 - Grafo (Texto)", graphTextPanel);
        
        // Aba 3: Grafo de Operadores (Visual)
        JScrollPane graphVisualScrollPane = new JScrollPane(graphVisualizationPanel);
        graphVisualScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        graphVisualScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        graphVisualScrollPane.setPreferredSize(new Dimension(800, 600));
        resultsTabbedPane.addTab("HU3 - Grafo (Visual)", graphVisualScrollPane);
        
        // Aba 4: Plano de Execução (Texto)
        JPanel executionTextPanel = new JPanel(new BorderLayout());
        executionTextPanel.add(new JScrollPane(executionPlanArea), BorderLayout.CENTER);
        resultsTabbedPane.addTab("HU5 - Plano (Texto)", executionTextPanel);
        
        // Aba 5: Plano de Execução (Visual)
        JScrollPane executionVisualScrollPane = new JScrollPane(executionPlanPanel);
        executionVisualScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        executionVisualScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        executionVisualScrollPane.setPreferredSize(new Dimension(800, 400));
        resultsTabbedPane.addTab("HU5 - Plano (Visual)", executionVisualScrollPane);
        
        // Aba 6: Estatísticas de Otimização
        JPanel statsPanel = new JPanel(new BorderLayout());
        statsPanel.add(new JScrollPane(optimizationStatsArea), BorderLayout.CENTER);
        resultsTabbedPane.addTab("HU4 - Otimização", statsPanel);
        
        contentPanel.add(resultsTabbedPane);
        
        // Status bar
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusPanel.add(statusLabel);
        
        // Adiciona componentes ao frame
        add(contentPanel, BorderLayout.CENTER);
        add(statusPanel, BorderLayout.SOUTH);
    }

    /**
     * Configura os event handlers.
     */
    private void setupEventHandlers() {
        processButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                processQuery();
            }
        });
        
        clearButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearAll();
            }
        });
    }

    /**
     * Inicializa o sistema (esquema, parser, otimizador).
     */
    private void initializeSystem() {
        try {
            schema = new DatabaseSchema();
            parser = new SQLParser(schema);
            optimizer = new QueryOptimizer();
            
            // Adiciona exemplo de consulta
            String exampleQuery = "SELECT p.Nome, c.Nome " +
                                "FROM Produto p " +
                                "JOIN Pedido_has_Produto php ON p.idProduto = php.Produto_idProduto " +
                                "JOIN Pedido ped ON php.Pedido_idPedido = ped.idPedido " +
                                "JOIN Cliente c ON ped.Cliente_idCliente = c.idCliente " +
                                "WHERE p.Preco > 100 AND c.TipoCliente_idTipoCliente = 1";
            
            sqlInputArea.setText(exampleQuery);
            statusLabel.setText("Sistema inicializado. Exemplo de consulta carregado.");
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Erro ao inicializar sistema: " + e.getMessage(), 
                "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Processa a consulta SQL inserida pelo usuário.
     */
    private void processQuery() {
        String sqlQuery = sqlInputArea.getText().trim();
        
        if (sqlQuery.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Por favor, insira uma consulta SQL.", 
                "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try {
            statusLabel.setText("Processando consulta...");
            processButton.setEnabled(false);
            
            // HU1: Parse e validação
            currentQuery = parser.parse(sqlQuery);
            
            // HU2: Conversão para álgebra relacional
            currentAlgebra = RelationalAlgebra.convertFromSQL(currentQuery);
            algebraOutputArea.setText(currentAlgebra.toString());
            
            // HU3: Construção do grafo de operadores
            originalGraph = new OperatorGraph();
            originalGraph.buildFromAlgebra(currentAlgebra);
            graphOutputArea.setText(originalGraph.getGraphRepresentation());
            
            // HU4: Otimização
            optimizedGraph = optimizer.optimize(originalGraph);
            displayOptimizationStats();
            
            // HU5: Plano de execução
            displayExecutionPlan();
            
            // Atualiza painéis visuais
            updateVisualPanels();
            
            statusLabel.setText("Consulta processada com sucesso!");
            
        } catch (SQLParser.SQLParseException e) {
            JOptionPane.showMessageDialog(this, 
                "Erro na consulta SQL: " + e.getMessage(), 
                "Erro de Parsing", JOptionPane.ERROR_MESSAGE);
            statusLabel.setText("Erro ao processar consulta: " + e.getMessage());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Erro inesperado: " + e.getMessage(), 
                "Erro", JOptionPane.ERROR_MESSAGE);
            statusLabel.setText("Erro inesperado: " + e.getMessage());
        } finally {
            processButton.setEnabled(true);
        }
    }

    /**
     * Exibe as estatísticas de otimização.
     */
    private void displayOptimizationStats() {
        StringBuilder stats = new StringBuilder();
        
        if (originalGraph != null && optimizedGraph != null) {
            var optimizationStats = optimizer.getOptimizationStats(originalGraph, optimizedGraph);
            
            stats.append("=== ESTATÍSTICAS DE OTIMIZAÇÃO ===\n\n");
            stats.append("Custo Original: ").append(optimizationStats.get("originalCost")).append("\n");
            stats.append("Custo Otimizado: ").append(optimizationStats.get("optimizedCost")).append("\n");
            stats.append("Melhoria: ").append(String.format("%.2f", optimizationStats.get("improvement"))).append("%\n\n");
            
            stats.append("=== HEURÍSTICAS APLICADAS ===\n");
            stats.append("✓ Seleções movidas para baixo (reduz tuplas primeiro)\n");
            stats.append("✓ Projeções movidas para baixo (reduz atributos primeiro)\n");
            stats.append("✓ JOINs reordenados por seletividade\n");
            stats.append("✓ Produtos cartesianos evitados\n");
        }
        
        optimizationStatsArea.setText(stats.toString());
    }

    /**
     * Exibe o plano de execução.
     */
    private void displayExecutionPlan() {
        StringBuilder plan = new StringBuilder();
        
        if (optimizedGraph != null) {
            plan.append("=== PLANO DE EXECUÇÃO OTIMIZADO ===\n\n");
            
            var executionOrder = optimizedGraph.getExecutionOrder();
            for (int i = 0; i < executionOrder.size(); i++) {
                var node = executionOrder.get(i);
                plan.append(String.format("%2d. %s\n", i + 1, node.getFullDescription()));
                
                if (node.getDetails() != null && !node.getDetails().isEmpty()) {
                    plan.append("     Detalhes: ").append(node.getDetails()).append("\n");
                }
                
                plan.append("     Custo: ").append(String.format("%.2f", node.getEstimatedCost())).append("\n\n");
            }
            
            plan.append("Custo Total: ").append(String.format("%.2f", optimizedGraph.getTotalCost()));
        }
        
        executionPlanArea.setText(plan.toString());
    }

    /**
     * Atualiza os painéis de visualização gráfica.
     */
    private void updateVisualPanels() {
        if (optimizedGraph != null) {
            // Atualiza o painel de visualização do grafo
            graphVisualizationPanel.setGraph(optimizedGraph);
            
            // Atualiza o painel de plano de execução
            executionPlanPanel.setGraph(optimizedGraph);
        }
    }
    
    /**
     * Limpa todas as áreas de texto.
     */
    private void clearAll() {
        sqlInputArea.setText("");
        algebraOutputArea.setText("");
        graphOutputArea.setText("");
        executionPlanArea.setText("");
        optimizationStatsArea.setText("");
        statusLabel.setText("Áreas limpas. Pronto para nova consulta.");
        
        // Limpa painéis visuais
        graphVisualizationPanel.setGraph(null);
        executionPlanPanel.setGraph(null);
        
        currentQuery = null;
        currentAlgebra = null;
        originalGraph = null;
        optimizedGraph = null;
    }

    /**
     * Método principal para executar a aplicação.
     */
    public static void main(String[] args) {
        // Configura o look and feel do sistema
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Se não conseguir definir o look and feel, usa o padrão
            System.out.println("Não foi possível definir o look and feel: " + e.getMessage());
        }
        
        // Executa a interface gráfica na EDT
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new MainFrame().setVisible(true);
            }
        });
    }
}
