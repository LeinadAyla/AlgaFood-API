package com.algafood.algafood_api.domain.exception;

// Estende EntidadeNaoEncontradaException, que já é mapeada para o status 404
public class UsuarioNaoEncontradoException extends EntidadeNaoEncontradaException {

    private static final long serialVersionUID = 1L;

    public UsuarioNaoEncontradoException(String mensagem) {
        super(mensagem);
    }

    public UsuarioNaoEncontradoException(Long usuarioId) {
        this(String.format("Não existe um cadastro de usuário com o código %d", usuarioId));
    }
}