package com.algafood.algafood_api.domain.filter;

import java.time.OffsetDateTime;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.format.annotation.DateTimeFormat.ISO;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class PedidoFilter {

    private Long clienteId;
    private Long restauranteId;

    // Usamos @DateTimeFormat(iso = ISO.DATE_TIME) para garantir que o Spring
    // consiga fazer o parse do parâmetro da URL corretamente para OffsetDateTime.
    @DateTimeFormat(iso = ISO.DATE_TIME)
    private OffsetDateTime dataCriacaoInicio;

    @DateTimeFormat(iso = ISO.DATE_TIME)
    private OffsetDateTime dataCriacaoFim;
}