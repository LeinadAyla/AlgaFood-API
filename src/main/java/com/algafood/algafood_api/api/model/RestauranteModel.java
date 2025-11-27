package com.algafood.algafood_api.api.model;

import java.math.BigDecimal;

import com.algafood.algafood_api.api.model.view.RestauranteView;
import com.fasterxml.jackson.annotation.JsonView;

import lombok.Getter;
import lombok.Setter;

// DTO de SAÍDA: Representa a forma como o Restaurante é exposto na API.
@Getter
@Setter
public class RestauranteModel {

    // JsonView para visualizações de Listagem Curta e Resumo
    @JsonView({RestauranteView.Resumo.class, RestauranteView.ApenasNome.class}) 
    private Long id;
    
    // JsonView para visualizações de Listagem Curta e Resumo
    @JsonView({RestauranteView.Resumo.class, RestauranteView.ApenasNome.class})
    private String nome;
    
    // JsonView apenas para a visualização Resumo (exclui a view ApenasNome)
    @JsonView(RestauranteView.Resumo.class)
    private BigDecimal taxaFrete;
    
    // JsonView apenas para a visualização Resumo (exclui a view ApenasNome)
    @JsonView(RestauranteView.Resumo.class)
    private CozinhaModel cozinha;
}