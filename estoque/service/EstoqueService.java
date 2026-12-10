package br.com.estoque.service;

import br.com.estoque.model.Produto;
import br.com.estoque.storage.ProdutoRepository;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Regras de negocio e gravacao antes de confirmar alteracoes em memoria. */
public final class EstoqueService {
    private final ProdutoRepository repositorio;
    private final Map<String, Produto> produtos = new LinkedHashMap<>();

    public EstoqueService(ProdutoRepository repositorio) throws IOException {
        this.repositorio = repositorio;
        for (Produto p : repositorio.carregar()) produtos.put(p.getCodigo(), p);
    }

    public List<Produto> listar() { return new ArrayList<>(produtos.values()); }

    public void cadastrar(Produto novo) throws IOException {
        Map<String, Produto> copia = copiar();
        if (copia.containsKey(novo.getCodigo())) {
            throw new IllegalArgumentException("Já existe um produto com o código " + novo.getCodigo() + ".");
        }
        copia.put(novo.getCodigo(), novo);
        confirmar(copia);
    }

    public void editar(String codigo, Produto editado) throws IOException {
        Map<String, Produto> copia = copiar();
        String chave = normalizar(codigo);
        exigirProduto(copia, chave);
        if (!chave.equals(editado.getCodigo())) {
            throw new IllegalArgumentException("O código de um produto cadastrado não pode ser alterado.");
        }
        copia.put(chave, editado);
        confirmar(copia);
    }

    public void excluir(String codigo) throws IOException {
        Map<String, Produto> copia = copiar();
        String chave = normalizar(codigo);
        exigirProduto(copia, chave);
        copia.remove(chave);
        confirmar(copia);
    }

    public void movimentar(String codigo, int quantidade, boolean entrada) throws IOException {
        if (quantidade <= 0) throw new IllegalArgumentException("Informe uma quantidade maior que zero.");
        Map<String, Produto> copia = copiar();
        String chave = normalizar(codigo);
        Produto p = exigirProduto(copia, chave);
        int nova;
        if (entrada) {
            try {
                nova = Math.addExact(p.getQuantidade(), quantidade);
            } catch (ArithmeticException ex) {
                throw new IllegalArgumentException("A quantidade ultrapassa o limite permitido.");
            }
        } else {
            if (quantidade > p.getQuantidade()) {
                throw new IllegalArgumentException("Estoque insuficiente. Disponível: " + p.getQuantidade() + " unidade(s).");
            }
            nova = p.getQuantidade() - quantidade;
        }
        copia.put(chave, p.comQuantidade(nova));
        confirmar(copia);
    }

    private Map<String, Produto> copiar() { return new LinkedHashMap<>(produtos); }

    private void confirmar(Map<String, Produto> copia) throws IOException {
        repositorio.salvar(new ArrayList<>(copia.values()));
        produtos.clear();
        produtos.putAll(copia);
    }

    private static String normalizar(String codigo) { return codigo.trim().toUpperCase(Locale.ROOT); }

    private static Produto exigirProduto(Map<String, Produto> base, String codigo) {
        Produto p = base.get(codigo);
        if (p == null) throw new IllegalArgumentException("Produto não encontrado: " + codigo);
        return p;
    }
}
