package com.algafood.algafood_api.domain.exception;

// Esta exceção será traduzida para o status HTTP 404 (Not Found)
// pelo nosso ApiExceptionHandler (assumindo que ele trata EntidadeNaoEncontradaException).
public class PedidoNaoEncontradoException extends EntidadeNaoEncontradaException {

    private static final long serialVersionUID = 1L;

    public PedidoNaoEncontradoException(String codigoPedido) {
        super(String.format("Não existe um pedido com o código %s", codigoPedido));
    }
}