package com.algafood.algafood_api.api.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CidadeResumoModel {

    private Long id;
    private String nome;
    private String estado; // Nome do Estado
}