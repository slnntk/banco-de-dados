package com.processador.model;

import java.util.*;

/**
 * Classe que representa o esquema completo do banco de dados.
 * Contém todas as tabelas e seus metadados conforme especificado no projeto.
 */
public class DatabaseSchema {
    private Map<String, TableMetadata> tables;

    public DatabaseSchema() {
        this.tables = new HashMap<>();
        initializeSchema2();
    }


    private void initializeSchema2() {
        // Tb1 - Tabela principal com Nome e id
        TableMetadata tb1 = new TableMetadata("Tb1");
        tb1.addPrimaryKey("pk");  // Chave primária para JOIN
        tb1.addAttribute("id");   // Campo usado na condição WHERE tb1.id > 300
        tb1.addAttribute("Nome"); // Campo selecionado no SELECT
        tables.put("tb1", tb1);

        // Tb2 - Tabela intermediária para JOIN
        TableMetadata tb2 = new TableMetadata("Tb2");
        tb2.addPrimaryKey("pk");  // Chave primária para JOIN com Tb3
        tb2.addForeignKey("fk", "Tb1"); // Chave estrangeira para JOIN com Tb1
        tables.put("tb2", tb2);

        // Tb3 - Tabela com salário
        TableMetadata tb3 = new TableMetadata("Tb3");
        tb3.addPrimaryKey("pk");  // Chave primária (não usada diretamente na consulta)
        tb3.addForeignKey("fk", "Tb2"); // Chave estrangeira para JOIN com Tb2
        tb3.addAttribute("sal");  // Campo usado na condição WHERE tb3.sal <> 0 e no SELECT
        tables.put("tb3", tb3);
    }

    /**
     * Inicializa o esquema do banco de dados com todas as tabelas e atributos
     * conforme especificado no documento do projeto.
     */
    private void initializeSchema() {
        // Categoria
        TableMetadata categoria = new TableMetadata("Categoria");
        categoria.addPrimaryKey("idCategoria");
        categoria.addAttribute("Descricao");
        tables.put("categoria", categoria);

        // Produto
        TableMetadata produto = new TableMetadata("Produto");
        produto.addPrimaryKey("idProduto");
        produto.addAttribute("Nome");
        produto.addAttribute("Descricao");
        produto.addAttribute("Preco");
        produto.addAttribute("QuantEstoque");
        produto.addForeignKey("Categoria_idCategoria", "Categoria");
        tables.put("produto", produto);

        // TipoCliente
        TableMetadata tipoCliente = new TableMetadata("TipoCliente");
        tipoCliente.addPrimaryKey("idTipoCliente");
        tipoCliente.addAttribute("Descricao");
        tables.put("tipocliente", tipoCliente);

        // Cliente
        TableMetadata cliente = new TableMetadata("Cliente");
        cliente.addPrimaryKey("idCliente");
        cliente.addAttribute("Nome");
        cliente.addAttribute("Email");
        cliente.addAttribute("Nascimento");
        cliente.addAttribute("Senha");
        cliente.addForeignKey("TipoCliente_idTipoCliente", "TipoCliente");
        cliente.addAttribute("DataRegistro");
        tables.put("cliente", cliente);

        // TipoEndereco
        TableMetadata tipoEndereco = new TableMetadata("TipoEndereco");
        tipoEndereco.addPrimaryKey("idTipoEndereco");
        tipoEndereco.addAttribute("Descricao");
        tables.put("tipoendereco", tipoEndereco);

        // Endereco
        TableMetadata endereco = new TableMetadata("Endereco");
        endereco.addPrimaryKey("idEndereco");
        endereco.addAttribute("EnderecoPadrao");
        endereco.addAttribute("Logradouro");
        endereco.addAttribute("Numero");
        endereco.addAttribute("Complemento");
        endereco.addAttribute("Bairro");
        endereco.addAttribute("Cidade");
        endereco.addAttribute("UF");
        endereco.addAttribute("CEP");
        endereco.addForeignKey("TipoEndereco_idTipoEndereco", "TipoEndereco");
        endereco.addForeignKey("Cliente_idCliente", "Cliente");
        tables.put("endereco", endereco);

        // Telefone
        TableMetadata telefone = new TableMetadata("Telefone");
        telefone.addAttribute("Numero");
        telefone.addForeignKey("Cliente_idCliente", "Cliente");
        tables.put("telefone", telefone);

        // Status
        TableMetadata status = new TableMetadata("Status");
        status.addPrimaryKey("idStatus");
        status.addAttribute("Descricao");
        tables.put("status", status);

        // Pedido
        TableMetadata pedido = new TableMetadata("Pedido");
        pedido.addPrimaryKey("idPedido");
        pedido.addForeignKey("Status_idStatus", "Status");
        pedido.addAttribute("DataPedido");
        pedido.addAttribute("ValorTotalPedido");
        pedido.addForeignKey("Cliente_idCliente", "Cliente");
        tables.put("pedido", pedido);

        // Pedido_has_Produto
        TableMetadata pedidoProduto = new TableMetadata("Pedido_has_Produto");
        pedidoProduto.addPrimaryKey("idPedidoProduto");
        pedidoProduto.addForeignKey("Pedido_idPedido", "Pedido");
        pedidoProduto.addForeignKey("Produto_idProduto", "Produto");
        pedidoProduto.addAttribute("Quantidade");
        pedidoProduto.addAttribute("PrecoUnitario");
        tables.put("pedido_has_produto", pedidoProduto);
    }

    /**
     * Verifica se uma tabela existe no esquema.
     * @param tableName Nome da tabela (case-insensitive)
     * @return true se a tabela existe, false caso contrário
     */
    public boolean tableExists(String tableName) {
        return tables.containsKey(tableName.toLowerCase());
    }

    /**
     * Obtém os metadados de uma tabela.
     * @param tableName Nome da tabela (case-insensitive)
     * @return TableMetadata da tabela ou null se não existir
     */
    public TableMetadata getTable(String tableName) {
        return tables.get(tableName.toLowerCase());
    }

    /**
     * Verifica se um atributo existe em uma tabela.
     * @param tableName Nome da tabela (case-insensitive)
     * @param attributeName Nome do atributo (case-insensitive)
     * @return true se o atributo existe na tabela, false caso contrário
     */
    public boolean attributeExists(String tableName, String attributeName) {
        TableMetadata table = getTable(tableName);
        if (table == null) {
            return false;
        }
        return table.getAttributes().stream()
                .anyMatch(attr -> attr.equalsIgnoreCase(attributeName));
    }

    /**
     * Obtém todas as tabelas do esquema.
     * @return Set com os nomes das tabelas
     */
    public Set<String> getAllTableNames() {
        return new HashSet<>(tables.keySet());
    }

    /**
     * Obtém todos os atributos de uma tabela.
     * @param tableName Nome da tabela (case-insensitive)
     * @return Set com os nomes dos atributos ou null se a tabela não existir
     */
    public Set<String> getTableAttributes(String tableName) {
        TableMetadata table = getTable(tableName);
        return table != null ? new HashSet<>(table.getAttributes()) : null;
    }

    /**
     * Obtém informações sobre chaves estrangeiras de uma tabela.
     * @param tableName Nome da tabela (case-insensitive)
     * @return Map com atributo -> tabela referenciada ou null se a tabela não existir
     */
    public Map<String, String> getForeignKeys(String tableName) {
        TableMetadata table = getTable(tableName);
        return table != null ? new HashMap<>(table.getForeignKeys()) : null;
    }
}
