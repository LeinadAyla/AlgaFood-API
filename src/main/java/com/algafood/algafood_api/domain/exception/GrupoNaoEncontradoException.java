package com.algafood.algafood_api.domain.exception;

// Estende EntidadeNaoEncontradaException, que já é mapeada para o status 404
public class GrupoNaoEncontradoException extends EntidadeNaoEncontradaException {

    private static final long serialVersionUID = 1L;

    public GrupoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }

    public GrupoNaoEncontradoException(Long grupoId) {
        this(String.format("Não existe um cadastro de grupo com o código %d", grupoId));
    }
}