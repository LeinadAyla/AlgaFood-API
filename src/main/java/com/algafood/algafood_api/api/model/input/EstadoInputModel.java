package com.algafood.algafood_api.api.model.input;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EstadoInputModel {

    // Apenas o nome é necessário para criar/atualizar um Estado.
    @NotBlank
    private String nome;

}