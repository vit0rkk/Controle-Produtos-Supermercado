package br.com.estoque.model;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.Objects;

/** Produto imutavel: toda alteracao gera uma nova instancia. */
public final class Produto {
    private final String codigo;
    private final String nome;
    private final String categoria;
    private final BigDecimal preco;
    private final int quantidade;
    private final int estoqueMinimo;

    public Produto(String codigo, String nome, String categoria,
                   BigDecimal preco, int quantidade, int estoqueMinimo) {
        String cod = Objects.requireNonNull(codigo, "Código obrigatório").trim().toUpperCase(Locale.ROOT);
        String nom = Objects.requireNonNull(nome, "Nome obrigatório").trim();
        String cat = Objects.requireNonNull(categoria, "Categoria obrigatória").trim();
        if (!cod.matches("[A-Z0-9._-]{1,32}")) {
            throw new IllegalArgumentException("O código deve ter de 1 a 32 caracteres: letras, números, ponto, _ ou -.");
        }
        if (nom.length() < 2 || nom.length() > 100 || nom.contains("\n") || nom.contains("\r")) {
            throw new IllegalArgumentException("O nome deve ter entre 2 e 100 caracteres, sem quebra de linha.");
        }
        if (cat.isEmpty() || cat.length() > 60 || cat.contains("\n") || cat.contains("\r")) {
            throw new IllegalArgumentException("A categoria deve ter entre 1 e 60 caracteres, sem quebra de linha.");
        }
        Objects.requireNonNull(preco, "Preço obrigatório");
        if (preco.signum() < 0 || preco.scale() > 2 || preco.compareTo(new BigDecimal("999999999.99")) > 0) {
            throw new IllegalArgumentException("O preço deve ser positivo ou zero, com no máximo 2 casas decimais.");
        }
        if (quantidade < 0 || estoqueMinimo < 0) {
            throw new IllegalArgumentException("Quantidade e estoque mínimo não podem ser negativos.");
        }
        this.codigo = cod;
        this.nome = nom;
        this.categoria = cat;
        this.preco = preco.setScale(2);
        this.quantidade = quantidade;
        this.estoqueMinimo = estoqueMinimo;
    }

    public String getCodigo() { return codigo; }
    public String getNome() { return nome; }
    public String getCategoria() { return categoria; }
    public BigDecimal getPreco() { return preco; }
    public int getQuantidade() { return quantidade; }
    public int getEstoqueMinimo() { return estoqueMinimo; }
    public boolean estaAbaixoMinimo() { return quantidade <= estoqueMinimo; }

    public Produto comQuantidade(int novaQuantidade) {
        return new Produto(codigo, nome, categoria, preco, novaQuantidade, estoqueMinimo);
    }
}
