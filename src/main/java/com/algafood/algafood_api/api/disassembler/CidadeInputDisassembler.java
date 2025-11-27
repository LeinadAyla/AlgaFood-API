package com.algafood.algafood_api.api.disassembler;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.algafood.algafood_api.api.model.input.CidadeInput;
import com.algafood.algafood_api.domain.model.Cidade;
import com.algafood.algafood_api.domain.model.Estado;

@Component
public class CidadeInputDisassembler {

    @Autowired
    private ModelMapper modelMapper;

    public Cidade toDomainObject(CidadeInput cidadeInput) {
        return modelMapper.map(cidadeInput, Cidade.class);
    }

    public void copyToDomainObject(CidadeInput cidadeInput, Cidade cidade) {
        // Para evitar o erro: org.hibernate.HibernateException: identifier of an instance of 
        // com.algafood.algafood_api.domain.model.Estado was altered
        // Precisamos instanciar um novo objeto Estado para evitar que o JPA tente alterar
        // o ID de um Estado que já está em cache (Estado referenciado na Cidade atual)
        cidade.setEstado(new Estado());

        modelMapper.map(cidadeInput, cidade);
    }
}