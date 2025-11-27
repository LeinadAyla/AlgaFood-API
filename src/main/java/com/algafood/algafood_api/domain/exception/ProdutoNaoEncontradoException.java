package com.algafood.algafood_api.domain.exception;

// Estende EntidadeNaoEncontradaException para que o ExceptionHandler
// retorne 404 (Not Found) quando for lançada.
public class ProdutoNaoEncontradoException extends EntidadeNaoEncontradaException {

    private static final long serialVersionUID = 1L;

    public ProdutoNaoEncontradoException(Long restauranteId, Long produtoId) {
        super(String.format("Não existe um cadastro de produto com código %d para o restaurante de código %d", 
                produtoId, restauranteId));
    }

    public ProdutoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}