package com.astaxdev.cardapio.controller;

import com.astaxdev.cardapio.model.Usuario;

public class SessaoController {
    private static final SessaoController INSTANCE = new SessaoController();
    private Usuario atual;

    private SessaoController() { }

    public static SessaoController getInstance() {
        return INSTANCE;
    }

    public void entrar(Usuario usuario) {
        this.atual = usuario;
    }

    public void sair() {
        this.atual = null;
    }

    public Usuario atual() {
        return atual;
    }
}
