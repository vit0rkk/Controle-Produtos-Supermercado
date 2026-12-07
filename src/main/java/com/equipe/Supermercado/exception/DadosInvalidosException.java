package com.equipe.Supermercado.exception;

/** Lançada quando os dados informados (nome, código, preço, quantidade...) são inválidos. */
public class DadosInvalidosException extends RegraDeNegocioException {

    public DadosInvalidosException(String mensagem) {
        super(mensagem);
    }
}
