package com.algafood.algafood_api.api.disassembler; // Use 'assembler' se não criar a pasta

import com.algafood.algafood_api.api.model.input.EstadoInputModel;
import com.algafood.algafood_api.domain.model.Estado;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

@Component
public class EstadoInputDisassembler {

    public Estado toDomainObject(EstadoInputModel estadoInput) {
        Estado estado = new Estado();
        BeanUtils.copyProperties(estadoInput, estado, "id");
        return estado;
    }
    
    public void copyToDomainObject(EstadoInputModel estadoInput, Estado estado) {
        BeanUtils.copyProperties(estadoInput, estado, "id");
    }
}