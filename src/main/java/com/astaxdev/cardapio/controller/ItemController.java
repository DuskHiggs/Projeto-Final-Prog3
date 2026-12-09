package com.astaxdev.cardapio.controller;

import com.astaxdev.cardapio.persistences.ItemDao;
import com.astaxdev.cardapio.model.Item;
import java.util.List;

public class ItemController {
    private final ItemDao dao = new ItemDao();

    public List<Item> listar() {
        return dao.listar();
    }

    public List<Item> buscarPorNome(String filtro) {
        return dao.buscarPorNome(filtro);
    }
}
