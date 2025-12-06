package com.algafood.algafood_api.domain.event;

import com.algafood.algafood_api.domain.model.Pedido;

public class PedidoCanceladoEvent {

    private final Pedido pedido;

    public PedidoCanceladoEvent(Pedido pedido) {
        this.pedido = pedido;
    }

    public Pedido getPedido() {
        return pedido;
    }
}
