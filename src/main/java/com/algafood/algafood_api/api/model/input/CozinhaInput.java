package com.algafood.algafood_api.api.model.input;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

// DTO de ENTRADA: Representa a forma como a Cozinha é recebida pela API (POST/PUT).
@Getter
@Setter
public class CozinhaInput {

    @NotBlank
    private String nome;

}