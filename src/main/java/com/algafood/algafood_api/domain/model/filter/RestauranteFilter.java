package com.algafood.algafood_api.domain.model.filter;

import java.math.BigDecimal;
import java.time.OffsetDateTime; // NOVO IMPORT

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class RestauranteFilter {

    private String nome;
    private BigDecimal taxaFreteInicial;
    private BigDecimal taxaFreteFinal;

    // ⭐ NOVO CAMPO DE FILTRO
    private OffsetDateTime dataAbertura;
    
    // Obs: Lombok (@Getter/@Setter) gerencia os métodos get/set automaticamente.
}