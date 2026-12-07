package com.equipe.Supermercado.model;

import java.math.BigDecimal;
import java.util.Objects;

import com.equipe.Supermercado.exception.DadosInvalidosException;
import com.equipe.Supermercado.exception.EstoqueInsuficienteException;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Produto vendido no supermercado. Identificado de forma única pelo código de barras. */
@Entity
@Table(name = "produtos")
public class Produto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String codigoBarras;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false)
    private BigDecimal preco;

    @Column(nullable = false)
    private Integer quantidadeEstoque;

    /** Construtor vazio exigido pelo JPA. */
    public Produto() {
    }

    // ---------- Regras do próprio produto ----------

    /**
     * Retira do estoque a quantidade vendida.
     *
     * @throws DadosInvalidosException      se a quantidade for nula ou menor/igual a zero
     * @throws EstoqueInsuficienteException se não houver estoque suficiente
     */
    public void baixarEstoque(Integer quantidade) {
        if (quantidade == null || quantidade <= 0) {
            throw new DadosInvalidosException("A quantidade da venda deve ser maior que zero!");
        }
        if (estoqueOuZero() <= 0) {
            throw new EstoqueInsuficienteException(
                    "Venda bloqueada: O produto '" + nome + "' está totalmente sem estoque!");
        }
        if (quantidadeEstoque < quantidade) {
            throw new EstoqueInsuficienteException(
                    "Venda bloqueada: Estoque insuficiente para '" + nome + "'. "
                            + "Disponível: " + quantidadeEstoque + " | Solicitado: " + quantidade);
        }
        quantidadeEstoque -= quantidade;
    }

    /**
     * Soma ao estoque a quantidade recebida (reposição).
     *
     * @throws DadosInvalidosException se a quantidade for nula, menor/igual a zero
     *                                 ou se o estoque ultrapassar o limite permitido
     */
    public void adicionarEstoque(Integer quantidade) {
        if (quantidade == null || quantidade <= 0) {
            throw new DadosInvalidosException("A quantidade da reposição deve ser maior que zero!");
        }
        try {
            quantidadeEstoque = Math.addExact(estoqueOuZero(), quantidade);
        } catch (ArithmeticException erro) {
            throw new DadosInvalidosException("Quantidade acima do limite permitido para o estoque!");
        }
    }

    /** Quantidade em estoque, tratando valor nulo como zero. */
    public int estoqueOuZero() {
        return quantidadeEstoque == null ? 0 : quantidadeEstoque;
    }

    /** Valor total em estoque (preço x quantidade). */
    public BigDecimal valorEmEstoque() {
        return preco.multiply(BigDecimal.valueOf(estoqueOuZero()));
    }

    // ---------- Getters e setters ----------

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCodigoBarras() { return codigoBarras; }
    public void setCodigoBarras(String codigoBarras) { this.codigoBarras = codigoBarras; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public BigDecimal getPreco() { return preco; }
    public void setPreco(BigDecimal preco) { this.preco = preco; }

    public Integer getQuantidadeEstoque() { return quantidadeEstoque; }
    public void setQuantidadeEstoque(Integer quantidadeEstoque) { this.quantidadeEstoque = quantidadeEstoque; }

    // ---------- equals / hashCode / toString ----------

    /** Dois produtos são iguais quando têm o mesmo código de barras. */
    @Override
    public boolean equals(Object outro) {
        if (this == outro) return true;
        if (!(outro instanceof Produto produto)) return false;
        return getCodigoBarras() != null && getCodigoBarras().equals(produto.getCodigoBarras());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(getCodigoBarras());
    }

    @Override
    public String toString() {
        return "Produto{id=" + id + ", codigoBarras=" + codigoBarras + ", nome=" + nome
                + ", preco=" + preco + ", quantidadeEstoque=" + quantidadeEstoque + "}";
    }
}
