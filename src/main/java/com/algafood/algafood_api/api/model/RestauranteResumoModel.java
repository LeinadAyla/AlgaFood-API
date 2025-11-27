// src/main/java/com/algafood/algafood_api/api/model/RestauranteResumoModel.java

package com.algafood.algafood_api.api.model;

import java.math.BigDecimal;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class RestauranteResumoModel {

    private Long id;
    private String nome;
    private BigDecimal taxaFrete;
    private CozinhaModel cozinha; // Vai usar o CozinhaModel existente
}