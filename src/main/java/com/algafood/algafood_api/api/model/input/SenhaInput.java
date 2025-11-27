package com.algafood.algafood_api.api.model.input;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SenhaInput {

    @NotBlank(message = "A senha atual é obrigatória.")
    private String senhaAtual;

    @NotBlank(message = "A nova senha é obrigatória.")
    private String novaSenha;

    // Embora a confirmação de senha geralmente seja validada no Service/Controller,
    // o campo é incluído no DTO para recebimento do dado.
    // Você pode adicionar um validador customizado (Constraint Validator) posteriormente se desejar.
    // private String confirmacaoNovaSenha; 
}