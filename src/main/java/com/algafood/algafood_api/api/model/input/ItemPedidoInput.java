package com.algafood.algafood_api.api.model.input;

import java.math.BigDecimal;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ItemPedidoInput {

    @NotNull
    private Long produtoId; // Referência direta ao ID do produto

    @NotNull
    @PositiveOrZero
    private Integer quantidade;

    private String observacao;
}