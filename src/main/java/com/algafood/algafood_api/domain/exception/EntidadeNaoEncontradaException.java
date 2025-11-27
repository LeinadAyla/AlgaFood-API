package com.algafood.algafood_api.domain.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

// Exceção de entidade não encontrada (erro 404 Not Found)
// A classe se torna CONCRETA para podermos instanciá-la nos Services.
// Removemos a palavra-chave 'abstract'.
@ResponseStatus(value = HttpStatus.NOT_FOUND)
public class EntidadeNaoEncontradaException extends NegocioException {

    private static final long serialVersionUID = 1L;

    public EntidadeNaoEncontradaException(String mensagem) {
        // Chama o construtor da NegocioException, que por sua vez chama o construtor de RuntimeException
        super(mensagem);
    }
}