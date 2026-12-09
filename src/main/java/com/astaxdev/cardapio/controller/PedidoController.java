package com.astaxdev.cardapio.controller;

import com.astaxdev.cardapio.persistences.PedidoDao;
import com.astaxdev.cardapio.model.Pedido;
import java.util.List;

public class PedidoController {
    private final PedidoDao dao = new PedidoDao();

    public void criar(Pedido pedido) {
        dao.inserir(pedido);
    }

    public List<Pedido> listar() {
        return dao.listar();
    }

    public void remover(int id) {
        dao.remover(id);
    }
}
