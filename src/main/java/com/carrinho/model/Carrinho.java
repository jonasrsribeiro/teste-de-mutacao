package com.carrinho.model;

import java.util.ArrayList;
import java.util.List;

public class Carrinho {

    private final List<ItemCarrinho> itens = new ArrayList<>();
    private final boolean ativo;

    public Carrinho(boolean ativo) {
        this.ativo = ativo;
    }

    public List<ItemCarrinho> getItens() {
        return itens;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void addItem(ItemCarrinho item) {
        itens.add(item);
    }

    public double calcularTotal() {
        double total = 0;
        for (ItemCarrinho item : itens) {
            total += item.getSubtotal();
        }
        return total;
    }

    public double calcularFrete() {
        double total = calcularTotal();
        if (total == 0 || !ativo) {
            return 0;
        }
        if (total > 200) {
            return 0;
        }
        if (total > 100) {
            return 15.0;
        }
        return 25.0;
    }

    public double calcularTotalComFrete() {
        return calcularTotal() + calcularFrete();
    }
}
