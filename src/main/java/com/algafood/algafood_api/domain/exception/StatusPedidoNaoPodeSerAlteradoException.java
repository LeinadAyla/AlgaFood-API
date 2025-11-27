package com.algafood.algafood_api.domain.exception;

public class StatusPedidoNaoPodeSerAlteradoException extends NegocioException {

    private static final long serialVersionUID = 1L;

    public StatusPedidoNaoPodeSerAlteradoException(String codigoPedido) {
        super(String.format("Status do pedido %s não pode ser alterado para o status desejado.", codigoPedido));
    }
}