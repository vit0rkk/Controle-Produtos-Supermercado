package com.equipe.Supermercado.exception;

/** Lançada quando não existe produto com o código de barras informado. */
public class ProdutoNaoEncontradoException extends RegraDeNegocioException {

    public ProdutoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
