package com.algafood.algafood_api.api.model.input;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

// ⭐ AGORA ESTENDE o UsuarioInput, herdando nome e email
@Getter
@Setter
public class UsuarioComSenhaInput extends UsuarioInput { 

    @NotBlank // A senha é OBRIGATÓRIA na criação de um novo usuário
    private String senha;
}