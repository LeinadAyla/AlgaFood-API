package com.algafood.algafood_api.api.model;

import java.math.BigDecimal;

import com.algafood.algafood_api.api.model.view.RestauranteView;
import com.fasterxml.jackson.annotation.JsonView;

// DTO de SAÍDA: Representa a forma como o Restaurante é exposto na API.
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

    // ===== Getters e Setters explícitos =====

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public BigDecimal getTaxaFrete() {
        return taxaFrete;
    }

    public void setTaxaFrete(BigDecimal taxaFrete) {
        this.taxaFrete = taxaFrete;
    }

    public CozinhaModel getCozinha() {
        return cozinha;
    }

    public void setCozinha(CozinhaModel cozinha) {
        this.cozinha = cozinha;
    }
}
