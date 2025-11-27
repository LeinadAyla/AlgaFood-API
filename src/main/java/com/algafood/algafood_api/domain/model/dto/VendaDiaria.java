package com.algafood.algafood_api.domain.model.dto;

import java.math.BigDecimal;
// Importante: Remover java.util.Date

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class VendaDiaria {

    private String data; // <<-- Alterado de Date para String
    private Long totalVendas;
    private BigDecimal totalFaturado;
}