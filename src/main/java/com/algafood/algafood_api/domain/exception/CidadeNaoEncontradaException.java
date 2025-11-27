package com.algafood.algafood_api.domain.exception;

// Esta classe herda de EntidadeNaoEncontradaException,
// que por sua vez, deve herdar de ResponseStatusException (ou ser tratada no ExceptionHandler)
public class CidadeNaoEncontradaException extends EntidadeNaoEncontradaException {

    private static final long serialVersionUID = 1L;

    public CidadeNaoEncontradaException(String mensagem) {
        super(mensagem);
    }

    // Construtor que facilita o uso, recebendo apenas o ID
    public CidadeNaoEncontradaException(Long cidadeId) {
        this(String.format("Não existe um cadastro de cidade com código %d", cidadeId));
    }
}