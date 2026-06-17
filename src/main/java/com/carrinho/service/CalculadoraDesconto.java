package com.carrinho.service;

import com.carrinho.model.ItemCarrinho;

public class CalculadoraDesconto {

    public double calcularDesconto(ItemCarrinho item) {
        if (item.getQuantidade() > 10) {
            return item.getSubtotal() * 0.1;
        }
        return 0;
    }
}
