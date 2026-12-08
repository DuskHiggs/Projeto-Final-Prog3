package com.astaxdev.cardapio.persistences;

import com.astaxdev.cardapio.model.Categoria;
import com.astaxdev.cardapio.model.Item;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ItemDao {

    public List<Item> listar() {
        return buscarPorNome("");
    }

    public List<Item> buscarPorNome(String filtro) {
        List<Item> lista = new ArrayList<>();
        String sql = "SELECT id, nome, descricao, preco, categoria FROM item WHERE LOWER(nome) LIKE ? ORDER BY id";

        try (Connection c = ConexaoDB.conectar();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, "%" + (filtro == null ? "" : filtro.toLowerCase()) + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Item i = montar(rs);
                    i.setIngredientes(ingredientesDoItem(c, i.getId()));
                    lista.add(i);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar itens", e);
        }
        return lista;
    }

    public Item buscarPorId(int id) {
        String sql = "SELECT id, nome, descricao, preco, categoria FROM item WHERE id = ?";

        try (Connection c = ConexaoDB.conectar();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Item i = montar(rs);
                i.setIngredientes(ingredientesDoItem(c, i.getId()));
                return i;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar item " + id, e);
        }
    }

    public void inserir(Item i) {
        String sql = "INSERT INTO item (nome, descricao, preco, categoria) VALUES (?, ?, ?, ?)";

        try (Connection c = ConexaoDB.conectar()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, i.getNome());
                    ps.setString(2, i.getDescricao());
                    ps.setDouble(3, i.getPreco());
                    ps.setString(4, i.getTipo().name());
                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            i.setId(keys.getInt(1));
                        }
                    }
                }
                inserirIngredientes(c, i.getId(), i.getIngredientes());
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao inserir item", e);
        }
    }

    private List<String> ingredientesDoItem(Connection c, int itemId) throws SQLException {
        List<String> ingredientes = new ArrayList<>();
        String sql = "SELECT nome FROM ingrediente WHERE item_id = ? ORDER BY id";

        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, itemId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ingredientes.add(rs.getString("nome"));
                }
            }
        }
        return ingredientes;
    }

    private void inserirIngredientes(Connection c, int itemId, List<String> ingredientes) throws SQLException {
        if (ingredientes == null || ingredientes.isEmpty()) {
            return;
        }
        String sql = "INSERT INTO ingrediente (item_id, nome) VALUES (?, ?)";

        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (String nome : ingredientes) {
                ps.setInt(1, itemId);
                ps.setString(2, nome);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private Item montar(ResultSet rs) throws SQLException {
        Item i = new Item();
        i.setId(rs.getInt("id"));
        i.setNome(rs.getString("nome"));
        i.setDescricao(rs.getString("descricao"));
        i.setPreco(rs.getDouble("preco"));
        i.setTipo(Categoria.valueOf(rs.getString("categoria")));
        return i;
    }
}
