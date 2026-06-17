package com.carrinho.service;

public class CalculadoraDescontoFactory {

    public static CalculadoraDesconto criar(boolean clienteVip) {
        if (clienteVip) {
            return new DescontoVip();
        }
        return new DescontoPadrao();
    }
}
