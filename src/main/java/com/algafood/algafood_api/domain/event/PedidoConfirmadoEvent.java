package com.algafood.algafood_api.domain.event;

import com.algafood.algafood_api.domain.model.Pedido;

public class PedidoConfirmadoEvent {

    private final Pedido pedido;

    public PedidoConfirmadoEvent(Pedido pedido) {
        this.pedido = pedido;
    }

    public Pedido getPedido() {
        return pedido;
    }
}
