package com.algafood.algafood_api.api.assembler;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.algafood.algafood_api.api.model.CozinhaModel;
import com.algafood.algafood_api.domain.model.Cozinha;

// Converte Cozinha (Entidade) para CozinhaModel
@Component
public class CozinhaModelAssembler {

    @Autowired
    private ModelMapper modelMapper;

    // Converte uma única Entidade para o DTO
    public CozinhaModel toModel(Cozinha cozinha) {
        return modelMapper.map(cozinha, CozinhaModel.class);
    }

    // Converte uma lista de Entidades para uma lista de DTOs
    public List<CozinhaModel> toCollectionModel(List<Cozinha> cozinhas) {
        return cozinhas.stream()
                .map(cozinha -> toModel(cozinha))
                .collect(Collectors.toList());
    }
}