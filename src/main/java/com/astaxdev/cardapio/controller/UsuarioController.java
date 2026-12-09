package com.astaxdev.cardapio.controller;

import com.astaxdev.cardapio.persistences.UsuarioDao;
import com.astaxdev.cardapio.model.TipoUsuario;
import com.astaxdev.cardapio.model.Usuario;
import java.util.List;

public class UsuarioController {
    private final UsuarioDao dao = new UsuarioDao();

    public Usuario autenticar(String nome, String senha) {
        return dao.autenticar(nome, senha);
    }

    public void cadastrar(Usuario usuario) {
        dao.inserir(usuario);
    }

    public List<Usuario> listar() {
        return dao.listar();
    }

    public Usuario buscarPorId(int id) {
        return dao.buscarPorId(id);
    }

    public boolean atualizar(int id, String nome, String senha, TipoUsuario perfil) {
        Usuario u = dao.buscarPorId(id);
        if (u == null) {
            return false;
        }
        u.setUsername(nome);
        u.setSenha(senha);
        u.setPerfil(perfil);
        dao.atualizar(u);
        return true;
    }

    public void remover(int id) {
        dao.remover(id);
    }
}
