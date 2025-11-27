package com.algafood.algafood_api.domain.exception;

public class FotoProdutoNaoEncontradaException extends EntidadeNaoEncontradaException {

    private static final long serialVersionUID = 1L;

    public FotoProdutoNaoEncontradaException(String mensagem) {
        super(mensagem);
    }
    
    // Construtor para usar no método buscarOuFalhar, se necessário
    public FotoProdutoNaoEncontradaException(Long restauranteId, Long produtoId) {
        this(String.format("Não existe um cadastro de foto para o produto de código %d do restaurante de código %d", 
                produtoId, restauranteId));
    }

}