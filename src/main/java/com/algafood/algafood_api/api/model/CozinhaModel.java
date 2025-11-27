package com.algafood.algafood_api.api.model;

import lombok.Getter;
import lombok.Setter;

// DTO de SAÍDA: Representa a forma como a Cozinha é exposta na API.
@Getter
@Setter
public class CozinhaModel {

    private Long id;
    private String nome;

}