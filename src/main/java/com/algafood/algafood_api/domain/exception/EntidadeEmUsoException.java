package com.algafood.algafood_api.domain.exception;

// Imports de HttpStatus e ResponseStatus REMOVIDOS

// Anotação @ResponseStatus REMOVIDA
public class EntidadeEmUsoException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public EntidadeEmUsoException(String mensagem) {
        super(mensagem);
    }
}