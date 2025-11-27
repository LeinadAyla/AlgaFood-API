package com.algafood.algafood_api.api.model.input;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GrupoInput {

    @NotBlank(message = "O nome do grupo é obrigatório.")
    private String nome;

}