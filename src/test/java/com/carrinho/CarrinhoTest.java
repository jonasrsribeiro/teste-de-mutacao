package com.carrinho;

import com.carrinho.model.Carrinho;
import com.carrinho.model.ItemCarrinho;
import com.carrinho.model.Produto;
import com.carrinho.model.Produto.Categoria;
import com.carrinho.service.CalculadoraDesconto;
import com.carrinho.service.CalculadoraDescontoFactory;
import com.carrinho.service.DescontoPadrao;
import com.carrinho.service.DescontoVip;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CarrinhoTest {

    @Test
    void itemSubtotalCalculadoCorretamente() {
        Produto produto = new Produto("Notebook", 1500.0, Categoria.ELETRONICO);
        ItemCarrinho item = new ItemCarrinho(produto, 3);
        assertEquals(4500.0, item.getSubtotal());
    }

    @Test
    void totalCarrinhoVazioEhZero() {
        Carrinho carrinho = new Carrinho(true);
        assertEquals(0.0, carrinho.calcularTotal());
    }

    @Test
    void totalComMultiplosItens() {
        Carrinho carrinho = new Carrinho(true);
        carrinho.addItem(new ItemCarrinho(new Produto("Camiseta", 50.0, Categoria.VESTUARIO), 2));
        carrinho.addItem(new ItemCarrinho(new Produto("Arroz", 10.0, Categoria.ALIMENTICIO), 3));
        assertEquals(130.0, carrinho.calcularTotal());
    }

    @Test
    void freteCarrinhoInativo() {
        Carrinho carrinho = new Carrinho(false);
        carrinho.addItem(new ItemCarrinho(new Produto("TV", 50.0, Categoria.ELETRONICO), 1));
        assertEquals(0.0, carrinho.calcularFrete());
    }

    @Test
    void freteCarrinhoVazioEhZero() {
        Carrinho carrinho = new Carrinho(true);
        assertEquals(0.0, carrinho.calcularFrete());
    }

    @Test
    void freteTotalAcima200EhGratis() {
        Carrinho carrinho = new Carrinho(true);
        carrinho.addItem(new ItemCarrinho(new Produto("TV 4K", 250.0, Categoria.ELETRONICO), 1));
        assertEquals(0.0, carrinho.calcularFrete());
    }

    @Test
    void freteTotalEntre100e200EhQuinze() {
        Carrinho carrinho = new Carrinho(true);
        carrinho.addItem(new ItemCarrinho(new Produto("Fone Bluetooth", 150.0, Categoria.ELETRONICO), 1));
        assertEquals(15.0, carrinho.calcularFrete());
    }

    @Test
    void freteTotalAbaixo100EhVinteCinco() {
        Carrinho carrinho = new Carrinho(true);
        carrinho.addItem(new ItemCarrinho(new Produto("Caneca", 50.0, Categoria.VESTUARIO), 1));
        assertEquals(25.0, carrinho.calcularFrete());
    }

    @Test
    void semDescontoParaQuantidadeIgualA10() {
        Produto produto = new Produto("Caderno", 10.0, Categoria.ALIMENTICIO);
        ItemCarrinho item = new ItemCarrinho(produto, 10);
        CalculadoraDesconto calc = new DescontoPadrao();
        assertEquals(0.0, calc.calcularDesconto(item));
    }

    @Test
    void comDescontoParaQuantidadeAcimaDe10() {
        Produto produto = new Produto("Caderno", 10.0, Categoria.ALIMENTICIO);
        ItemCarrinho item = new ItemCarrinho(produto, 11);
        CalculadoraDesconto calc = new DescontoPadrao();
        assertEquals(11.0, calc.calcularDesconto(item));
    }

    @Test
    void descontoVipAdiciona5PorcentoParaEletronico() {
        Produto produto = new Produto("Tablet", 10.0, Categoria.ELETRONICO);
        ItemCarrinho item = new ItemCarrinho(produto, 11);
        CalculadoraDesconto calc = new DescontoVip();
        assertEquals(16.5, calc.calcularDesconto(item));
    }

    @Test
    void descontoVipNaoAdicionalParaAlimenticio() {
        Produto produto = new Produto("Feijao", 10.0, Categoria.ALIMENTICIO);
        ItemCarrinho item = new ItemCarrinho(produto, 11);
        CalculadoraDesconto calc = new DescontoVip();
        assertEquals(11.0, calc.calcularDesconto(item));
    }

    @Test
    void factoryRetornaVipParaClienteVip() {
        CalculadoraDesconto calc = CalculadoraDescontoFactory.criar(true);
        assertInstanceOf(DescontoVip.class, calc);
    }

    @Test
    void factoryRetornaPadraoParaNaoVip() {
        CalculadoraDesconto calc = CalculadoraDescontoFactory.criar(false);
        assertInstanceOf(DescontoPadrao.class, calc);
    }

    @Test
    void totalComFreteCorreto() {
        Carrinho carrinho = new Carrinho(true);
        carrinho.addItem(new ItemCarrinho(new Produto("Caneca", 50.0, Categoria.VESTUARIO), 1));
        assertEquals(75.0, carrinho.calcularTotalComFrete());
    }

    @Test
    void freteComTotalExatamente200EhQuinze() {
        Carrinho carrinho = new Carrinho(true);
        carrinho.addItem(new ItemCarrinho(new Produto("Produto", 200.0, Categoria.ELETRONICO), 1));
        assertEquals(15.0, carrinho.calcularFrete());
    }

    @Test
    void freteComTotalExatamente100EhVinteCinco() {
        Carrinho carrinho = new Carrinho(true);
        carrinho.addItem(new ItemCarrinho(new Produto("Produto", 100.0, Categoria.ELETRONICO), 1));
        assertEquals(25.0, carrinho.calcularFrete());
    }

    @Test
    void isAtivoRetornaTrue() {
        assertTrue(new Carrinho(true).isAtivo());
    }

    @Test
    void isAtivoRetornaFalse() {
        assertFalse(new Carrinho(false).isAtivo());
    }

    @Test
    void getItensRetornaListaComItensAdicionados() {
        Carrinho carrinho = new Carrinho(true);
        ItemCarrinho item = new ItemCarrinho(new Produto("Camiseta", 50.0, Categoria.VESTUARIO), 2);
        carrinho.addItem(item);
        assertEquals(1, carrinho.getItens().size());
        assertSame(item, carrinho.getItens().get(0));
    }

    @Test
    void produtoGetNomeRetornaNomeCorreto() {
        Produto produto = new Produto("Notebook", 1500.0, Categoria.ELETRONICO);
        assertEquals("Notebook", produto.getNome());
    }
}
