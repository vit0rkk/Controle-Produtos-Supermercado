package com.equipe.Supermercado.exception;

/**
 * Exceção base para qualquer violação de regra de negócio do sistema.
 * As telas capturam esta classe para exibir a mensagem ao usuário.
 */
public class RegraDeNegocioException extends RuntimeException {

    public RegraDeNegocioException(String mensagem) {
        super(mensagem);
    }
}
