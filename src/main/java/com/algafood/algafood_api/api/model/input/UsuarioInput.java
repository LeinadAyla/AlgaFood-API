// O arquivo UsuarioInput.java DEVE ser alterado
package com.algafood.algafood_api.api.model.input;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UsuarioInput {

    @NotBlank
    private String nome;

    @NotBlank
    @Email
    private String email;

    // ⚠️ Importante: O @NotBlank FOI REMOVIDO aqui. 
    // A senha neste DTO será nula no PUT se não for enviada, permitindo a atualização parcial.
    private String senha; 
}