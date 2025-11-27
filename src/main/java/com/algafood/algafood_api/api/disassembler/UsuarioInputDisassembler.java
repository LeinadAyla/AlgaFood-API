package com.algafood.algafood_api.api.disassembler;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.algafood.algafood_api.api.model.input.UsuarioComSenhaInput; // Import necessário
import com.algafood.algafood_api.api.model.input.UsuarioInput;
import com.algafood.algafood_api.domain.model.Usuario;

@Component
public class UsuarioInputDisassembler {

    @Autowired
    private ModelMapper modelMapper;

    // Método para mapeamento de DTOs de Atualização (UsuarioInput)
    public Usuario toDomainObject(UsuarioInput usuarioInput) {
        return modelMapper.map(usuarioInput, Usuario.class);
    }
    
    // ⭐ NOVO MÉTODO (SOBRECARGA): PARA MAPEAMENTO DE NOVOS USUÁRIOS (UsuarioComSenhaInput)
    // ESTE MÉTODO RESOLVE O ERRO DE COMPILAÇÃO NO UsuarioController.java
    public Usuario toDomainObject(UsuarioComSenhaInput usuarioComSenhaInput) {
        return modelMapper.map(usuarioComSenhaInput, Usuario.class);
    }

    // Método para copiar propriedades (uso em PUT)
    public void copyToDomainObject(UsuarioInput usuarioInput, Usuario usuario) {
        // ... Lógica de cópia, mantendo a senha intacta se não enviada
        modelMapper.map(usuarioInput, usuario);
    }
}