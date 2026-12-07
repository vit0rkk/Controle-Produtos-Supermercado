package com.equipe.Supermercado.exception;

/** Lançada quando a quantidade pedida na venda é maior que a disponível em estoque. */
public class EstoqueInsuficienteException extends RegraDeNegocioException {

    public EstoqueInsuficienteException(String mensagem) {
        super(mensagem);
    }
}
