package com.carrinho.service;

import com.carrinho.model.ItemCarrinho;
import com.carrinho.model.Produto;

public class DescontoVip extends CalculadoraDesconto {

    @Override
    public double calcularDesconto(ItemCarrinho item) {
        double descontoBase = super.calcularDesconto(item);
        double extra = 0;
        if (item.getProduto().getCategoria() == Produto.Categoria.ELETRONICO) {
            extra = item.getSubtotal() * 0.05;
        }
        return descontoBase + extra;
    }
}
