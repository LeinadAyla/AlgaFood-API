package com.algafood.algafood_api.domain.exception;

// Exceção específica para Cozinha não encontrada (erro 404 Not Found)
// Herda de EntidadeNaoEncontradaException, pegando o @ResponseStatus(NOT_FOUND)
public class CozinhaNaoEncontradaException extends EntidadeNaoEncontradaException {

    private static final long serialVersionUID = 1L;

    public CozinhaNaoEncontradaException(String mensagem) {
        super(mensagem);
    }

    // Construtor auxiliar para facilitar a escrita no código (ex: throw new CozinhaNaoEncontradaException(cozinhaId))
    public CozinhaNaoEncontradaException(Long cozinhaId) {
        this(String.format("Não existe um cadastro de cozinha com o código %d", cozinhaId));
    }
}