package com.algafood.algafood_api.api.model.input;

import java.math.BigDecimal;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.Setter;

// DTO de ENTRADA: Representa a forma como o Restaurante é recebido pela API (POST/PUT).
@Getter
@Setter
public class RestauranteInput {

    @NotBlank
    private String nome;

    @NotNull
    @PositiveOrZero
    private BigDecimal taxaFrete;

    // Usamos @Valid e @NotNull no DTO de ID para validar se o ID da Cozinha foi informado
    @Valid
    @NotNull
    private CozinhaIdInput cozinha; // Será criado no próximo passo
}