package com.equipe.Supermercado.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.equipe.Supermercado.exception.DadosInvalidosException;
import com.equipe.Supermercado.exception.ProdutoNaoEncontradoException;
import com.equipe.Supermercado.model.Movimentacao;
import com.equipe.Supermercado.model.Produto;
import com.equipe.Supermercado.model.TipoMovimentacao;
import com.equipe.Supermercado.repository.MovimentacaoRepository;
import com.equipe.Supermercado.repository.ProdutoRepository;

@Service
public class EstoqueService {

    private final ProdutoRepository produtoRepository;
    private final MovimentacaoRepository movimentacaoRepository;

    public EstoqueService(ProdutoRepository produtoRepository, MovimentacaoRepository movimentacaoRepository) {
        this.produtoRepository = produtoRepository;
        this.movimentacaoRepository = movimentacaoRepository;
    }

    // Regra de negócio 1: consultar o estoque de um produto antes da venda
    @Transactional(readOnly = true)
    public Integer obterQuantidadePorCodigo(String codigoBarras) {
        Produto produto = produtoRepository.findByCodigoBarras(codigoBarras)
                .orElseThrow(() -> new ProdutoNaoEncontradoException(
                        "Produto com código " + codigoBarras + " não encontrado!"));
        return produto.getQuantidadeEstoque();
    }

    // Regra de negócio 2: registrar a venda, dar baixa no estoque e gravar a movimentação de saída
    @Transactional
    public Produto processarSaidaFrenteCaixa(String codigoBarras, Integer quantidadeSolicitada) {
        if (quantidadeSolicitada == null || quantidadeSolicitada <= 0) {
            throw new DadosInvalidosException("A quantidade da venda deve ser maior que zero!");
        }

        // Busca o produto já bloqueando a linha, evitando vendas simultâneas acima do estoque
        Produto produto = produtoRepository.buscarParaAtualizacao(codigoBarras)
                .orElseThrow(() -> new ProdutoNaoEncontradoException("Produto não cadastrado no sistema!"));

        // A própria entidade valida (estoque zerado ou insuficiente) e desconta a quantidade
        produto.baixarEstoque(quantidadeSolicitada);
        Produto produtoAtualizado = produtoRepository.save(produto);

        movimentacaoRepository.save(
                new Movimentacao(produtoAtualizado, TipoMovimentacao.SAIDA, quantidadeSolicitada));

        return produtoAtualizado;
    }

    // Regra de negócio 3: repor o estoque de um produto já cadastrado e gravar a movimentação de entrada
    @Transactional
    public Produto processarEntrada(String codigoBarras, Integer quantidadeRecebida) {
        if (quantidadeRecebida == null || quantidadeRecebida <= 0) {
            throw new DadosInvalidosException("A quantidade da reposição deve ser maior que zero!");
        }

        Produto produto = produtoRepository.buscarParaAtualizacao(codigoBarras)
                .orElseThrow(() -> new ProdutoNaoEncontradoException("Produto não cadastrado no sistema!"));

        produto.adicionarEstoque(quantidadeRecebida);
        Produto produtoAtualizado = produtoRepository.save(produto);

        movimentacaoRepository.save(
                new Movimentacao(produtoAtualizado, TipoMovimentacao.ENTRADA, quantidadeRecebida));

        return produtoAtualizado;
    }
}
