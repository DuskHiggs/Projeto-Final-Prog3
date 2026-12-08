package com.astaxdev.cardapio.persistences;

import com.astaxdev.cardapio.model.TipoUsuario;
import com.astaxdev.cardapio.model.Usuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDao {

    public List<Usuario> listar() {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT id, username, senha, perfil FROM usuario ORDER BY id";

        try (Connection c = ConexaoDB.conectar();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(montar(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar usuarios", e);
        }
        return lista;
    }

    public Usuario buscarPorId(int id) {
        String sql = "SELECT id, username, senha, perfil FROM usuario WHERE id = ?";

        try (Connection c = ConexaoDB.conectar();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? montar(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar usuario " + id, e);
        }
    }

    public Usuario autenticar(String username, String senha) {
        String sql = "SELECT id, username, senha, perfil FROM usuario WHERE username = ? AND senha = ?";

        try (Connection c = ConexaoDB.conectar();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, senha);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? montar(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao autenticar", e);
        }
    }

    public void inserir(Usuario u) {
        String sql = "INSERT INTO usuario (username, senha, perfil) VALUES (?, ?, ?)";

        try (Connection c = ConexaoDB.conectar();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, u.getUsername());
            ps.setString(2, u.getSenha());
            ps.setString(3, u.getPerfil().name());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    u.setId(keys.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao inserir usuario", e);
        }
    }

    public void atualizar(Usuario u) {
        String sql = "UPDATE usuario SET username = ?, senha = ?, perfil = ? WHERE id = ?";

        try (Connection c = ConexaoDB.conectar();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, u.getUsername());
            ps.setString(2, u.getSenha());
            ps.setString(3, u.getPerfil().name());
            ps.setInt(4, u.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar usuario " + u.getId(), e);
        }
    }

    public void remover(int id) {
        String sql = "DELETE FROM usuario WHERE id = ?";

        try (Connection c = ConexaoDB.conectar();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao remover usuario " + id, e);
        }
    }

    private Usuario montar(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setId(rs.getInt("id"));
        u.setUsername(rs.getString("username"));
        u.setSenha(rs.getString("senha"));
        u.setPerfil(TipoUsuario.valueOf(rs.getString("perfil")));
        return u;
    }
}
