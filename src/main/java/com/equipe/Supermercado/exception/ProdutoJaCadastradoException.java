package com.equipe.Supermercado.exception;

/** Lançada ao tentar cadastrar um produto cujo código de barras já existe. */
public class ProdutoJaCadastradoException extends RegraDeNegocioException {

    public ProdutoJaCadastradoException(String mensagem) {
        super(mensagem);
    }
}
