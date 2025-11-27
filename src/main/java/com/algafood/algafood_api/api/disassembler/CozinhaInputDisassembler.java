package com.algafood.algafood_api.api.disassembler;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.algafood.algafood_api.api.model.input.CozinhaInput;
import com.algafood.algafood_api.domain.model.Cozinha;

// Converte CozinhaInput para Cozinha (Entidade)
@Component
public class CozinhaInputDisassembler {

    // O ModelMapper precisa ser configurado no SpringConfig, mas vamos usá-lo aqui
    @Autowired
    private ModelMapper modelMapper;

    public Cozinha toDomainObject(CozinhaInput cozinhaInput) {
        return modelMapper.map(cozinhaInput, Cozinha.class);
    }

    // Método de atualização (usado no PUT)
    public void copyToDomainObject(CozinhaInput cozinhaInput, Cozinha cozinha) {
        // Mapeia as propriedades de CozinhaInput para Cozinha (entidade de destino)
        modelMapper.map(cozinhaInput, cozinha);
    }
}