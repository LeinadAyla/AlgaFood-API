package com.algafood.algafood_api.api.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PedidoResumoModel {

    // Identificação do Pedido
    private String codigo;
    private BigDecimal subtotal;
    private BigDecimal taxaFrete;
    private BigDecimal valorTotal;
    private String status;
    private OffsetDateTime dataCriacao;
    
    // Associações (Apenas dados de Resumo)
    private RestauranteResumoModel restaurante;
    private UsuarioModel cliente; // O cliente é o usuário que fez o pedido
}