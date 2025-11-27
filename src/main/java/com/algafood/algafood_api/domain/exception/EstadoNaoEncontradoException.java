// EstadoNaoEncontradoException.java

package com.algafood.algafood_api.domain.exception;

// Estende a exceção base para 404
public class EstadoNaoEncontradoException extends EntidadeNaoEncontradaException {

    private static final long serialVersionUID = 1L;

    // Construtor que recebe o ID e já formata a mensagem
    public EstadoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }

    // Construtor auxiliar para o Service
    public EstadoNaoEncontradoException(Long estadoId) {
        this(String.format("Não existe um cadastro de estado com o código %d", estadoId));
    }
}