package com.equipe.Supermercado.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import com.equipe.Supermercado.exception.DadosInvalidosException;
import com.equipe.Supermercado.exception.EstoqueInsuficienteException;

class ProdutoTest {

    private Produto produto(String codigo, int estoque) {
        Produto p = new Produto();
        p.setCodigoBarras(codigo);
        p.setNome("Feijão 1kg");
        p.setPreco(new BigDecimal("8.50"));
        p.setQuantidadeEstoque(estoque);
        return p;
    }

    @Test
    void baixarEstoqueDescontaAQuantidade() {
        Produto p = produto("111", 10);

        p.baixarEstoque(4);

        assertEquals(6, p.getQuantidadeEstoque());
    }

    @Test
    void baixarEstoqueAceitaZerarOEstoque() {
        Produto p = produto("111", 3);

        p.baixarEstoque(3);

        assertEquals(0, p.getQuantidadeEstoque());
    }

    @Test
    void baixarEstoqueRejeitaQuantidadeNulaZeroOuNegativa() {
        Produto p = produto("111", 10);

        assertThrows(DadosInvalidosException.class, () -> p.baixarEstoque(null));
        assertThrows(DadosInvalidosException.class, () -> p.baixarEstoque(0));
        assertThrows(DadosInvalidosException.class, () -> p.baixarEstoque(-1));
        assertEquals(10, p.getQuantidadeEstoque());
    }

    @Test
    void baixarEstoqueRejeitaProdutoSemEstoque() {
        Produto p = produto("111", 0);

        EstoqueInsuficienteException erro = assertThrows(
                EstoqueInsuficienteException.class, () -> p.baixarEstoque(1));
        assertTrue(erro.getMessage().contains("sem estoque"));
    }

    @Test
    void baixarEstoqueRejeitaQuantidadeMaiorQueODisponivel() {
        Produto p = produto("111", 2);

        EstoqueInsuficienteException erro = assertThrows(
                EstoqueInsuficienteException.class, () -> p.baixarEstoque(5));
        assertTrue(erro.getMessage().contains("Estoque insuficiente"));
        assertEquals(2, p.getQuantidadeEstoque());
    }

    @Test
    void adicionarEstoqueSomaAQuantidade() {
        Produto p = produto("111", 10);

        p.adicionarEstoque(5);

        assertEquals(15, p.getQuantidadeEstoque());
    }

    @Test
    void adicionarEstoqueFuncionaComEstoqueZerado() {
        Produto p = produto("111", 0);

        p.adicionarEstoque(12);

        assertEquals(12, p.getQuantidadeEstoque());
    }

    @Test
    void adicionarEstoqueRejeitaQuantidadeNulaZeroOuNegativa() {
        Produto p = produto("111", 10);

        assertThrows(DadosInvalidosException.class, () -> p.adicionarEstoque(null));
        assertThrows(DadosInvalidosException.class, () -> p.adicionarEstoque(0));
        assertThrows(DadosInvalidosException.class, () -> p.adicionarEstoque(-3));
        assertEquals(10, p.getQuantidadeEstoque());
    }

    @Test
    void adicionarEstoqueRejeitaQuantidadeQueEstouraOLimite() {
        Produto p = produto("111", Integer.MAX_VALUE);

        assertThrows(DadosInvalidosException.class, () -> p.adicionarEstoque(1));
        assertEquals(Integer.MAX_VALUE, p.getQuantidadeEstoque());
    }

    @Test
    void estoqueOuZeroTrataNuloComoZero() {
        Produto p = new Produto();

        assertEquals(0, p.estoqueOuZero());
    }

    @Test
    void valorEmEstoqueMultiplicaPrecoPelaQuantidade() {
        Produto p = produto("111", 4);

        assertEquals(0, new BigDecimal("34.00").compareTo(p.valorEmEstoque()));
    }

    @Test
    void produtosComMesmoCodigoDeBarrasSaoIguais() {
        assertEquals(produto("111", 1), produto("111", 99));
        assertEquals(produto("111", 1).hashCode(), produto("111", 99).hashCode());
        assertNotEquals(produto("111", 1), produto("222", 1));
        assertNotEquals(new Produto(), new Produto());
    }
}
