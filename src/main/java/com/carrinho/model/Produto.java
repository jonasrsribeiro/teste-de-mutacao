package com.carrinho.model;

public class Produto {

    public enum Categoria {
        ELETRONICO, ALIMENTICIO, VESTUARIO
    }

    private final String nome;
    private final double preco;
    private final Categoria categoria;

    public Produto(String nome, double preco, Categoria categoria) {
        this.nome = nome;
        this.preco = preco;
        this.categoria = categoria;
    }

    public String getNome() {
        return nome;
    }

    public double getPreco() {
        return preco;
    }

    public Categoria getCategoria() {
        return categoria;
    }
}
