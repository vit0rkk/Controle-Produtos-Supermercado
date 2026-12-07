package com.equipe.Supermercado.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.equipe.Supermercado.exception.DadosInvalidosException;
import com.equipe.Supermercado.exception.ProdutoJaCadastradoException;
import com.equipe.Supermercado.model.Movimentacao;
import com.equipe.Supermercado.model.Produto;
import com.equipe.Supermercado.model.TipoMovimentacao;
import com.equipe.Supermercado.repository.MovimentacaoRepository;
import com.equipe.Supermercado.repository.ProdutoRepository;

@Service
public class ProdutoService {

    private final ProdutoRepository produtoRepository;
    private final MovimentacaoRepository movimentacaoRepository;

    public ProdutoService(ProdutoRepository produtoRepository, MovimentacaoRepository movimentacaoRepository) {
        this.produtoRepository = produtoRepository;
        this.movimentacaoRepository = movimentacaoRepository;
    }

    /**
     * Valida e cadastra um produto. Se o estoque inicial for maior que zero,
     * registra também uma movimentação de ENTRADA.
     */
    @Transactional
    public Produto cadastrarProduto(Produto produto) {

        if (produto.getNome() == null || produto.getNome().isBlank()) {
            throw new DadosInvalidosException("Nome obrigatório!");
        }

        if (produto.getCodigoBarras() == null || produto.getCodigoBarras().isBlank()) {
            throw new DadosInvalidosException("Código obrigatório!");
        }

        if (produtoRepository.findByCodigoBarras(produto.getCodigoBarras()).isPresent()) {
            throw new ProdutoJaCadastradoException("Produto já cadastrado!");
        }

        if (produto.getPreco() == null || produto.getPreco().compareTo(BigDecimal.ZERO) <= 0) {
            throw new DadosInvalidosException("Preço inválido!");
        }

        if (produto.getQuantidadeEstoque() == null || produto.getQuantidadeEstoque() < 0) {
            throw new DadosInvalidosException("Estoque inválido!");
        }

        Produto salvo = produtoRepository.save(produto);

        if (salvo.getQuantidadeEstoque() > 0) {
            movimentacaoRepository.save(
                    new Movimentacao(salvo, TipoMovimentacao.ENTRADA, salvo.getQuantidadeEstoque()));
        }

        return salvo;
    }

    @Transactional(readOnly = true)
    public List<Produto> listarProdutos() {
        return produtoRepository.findAll();
    }
}
