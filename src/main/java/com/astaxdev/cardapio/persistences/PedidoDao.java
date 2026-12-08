package com.astaxdev.cardapio.persistences;

import com.astaxdev.cardapio.model.Item;
import com.astaxdev.cardapio.model.Pedido;
import com.astaxdev.cardapio.model.Usuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class PedidoDao {

    private final ItemDao itemDao = new ItemDao();
    private final UsuarioDao usuarioDao = new UsuarioDao();

    public List<Pedido> listar() {
        List<Pedido> lista = new ArrayList<>();
        String sql = "SELECT id, descricao, mesa, item_id, cliente_id FROM pedido ORDER BY id";

        try (Connection c = ConexaoDB.conectar();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(montar(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar pedidos", e);
        }
        return lista;
    }

    public void inserir(Pedido p) {
        // Pedido customizado vem com um Item ainda nao persistido; grava primeiro.
        Item combo = p.getCombo();
        if (combo != null && combo.getId() == 0) {
            itemDao.inserir(combo);
        }

        String sql = "INSERT INTO pedido (descricao, mesa, item_id, cliente_id) VALUES (?, ?, ?, ?)";

        try (Connection c = ConexaoDB.conectar();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, p.getDescricao());
            ps.setString(2, p.getMesa());
            if (combo != null) {
                ps.setInt(3, combo.getId());
            } else {
                ps.setNull(3, java.sql.Types.INTEGER);
            }
            if (p.getCliente() != null) {
                ps.setInt(4, p.getCliente().getId());
            } else {
                ps.setNull(4, java.sql.Types.INTEGER);
            }
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    p.setId(keys.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao inserir pedido", e);
        }
    }

    public void remover(int id) {
        String sql = "DELETE FROM pedido WHERE id = ?";

        try (Connection c = ConexaoDB.conectar();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao remover pedido " + id, e);
        }
    }

    private Pedido montar(ResultSet rs) throws SQLException {
        Pedido p = new Pedido();
        p.setId(rs.getInt("id"));
        p.setDescricao(rs.getString("descricao"));
        p.setMesa(rs.getString("mesa"));

        int itemId = rs.getInt("item_id");
        if (!rs.wasNull()) {
            p.setCombo(itemDao.buscarPorId(itemId));
        }

        int clienteId = rs.getInt("cliente_id");
        if (!rs.wasNull()) {
            p.setCliente(usuarioDao.buscarPorId(clienteId));
        }

        return p;
    }
}
