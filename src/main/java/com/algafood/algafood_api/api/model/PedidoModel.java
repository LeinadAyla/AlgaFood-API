package com.algafood.algafood_api.api.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PedidoModel {
    
    // Detalhes do Pedido
    private String codigo;
    private BigDecimal subtotal;
    private BigDecimal taxaFrete;
    private BigDecimal valorTotal;
    private String status;
    
    private OffsetDateTime dataCriacao;
    private OffsetDateTime dataConfirmacao;
    private OffsetDateTime dataCancelamento;
    private OffsetDateTime dataEntrega;

    // Associações
    private RestauranteResumoModel restaurante;
    private UsuarioModel cliente;
    private FormaPagamentoModel formaPagamento;
    
    // Endereço de Entrega
    private EnderecoModel enderecoEntrega; // ⭐ Assumindo que você tem/terá o EnderecoModel
    
    // Itens do Pedido
    private List<ItemPedidoModel> itens; // ⭐ Assumindo que você tem/terá o ItemPedidoModel
}