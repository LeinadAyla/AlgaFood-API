package com.algafood.algafood_api.api.model.input;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

// Sub-DTO: Usado apenas para receber o ID da Cozinha em RestauranteInput
@Getter
@Setter
public class CozinhaIdInput {

    @NotNull
    private Long id;

}