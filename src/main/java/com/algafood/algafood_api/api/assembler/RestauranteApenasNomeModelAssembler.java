// src/main/java/com/algafood/algafood_api/api/assembler/RestauranteApenasNomeModelAssembler.java

package com.algafood.algafood_api.api.assembler;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.algafood.algafood_api.api.model.RestauranteApenasNomeModel;
import com.algafood.algafood_api.domain.model.Restaurante;

@Component
public class RestauranteApenasNomeModelAssembler {

    @Autowired
    private ModelMapper modelMapper;

    public RestauranteApenasNomeModel toModel(Restaurante restaurante) {
        return modelMapper.map(restaurante, RestauranteApenasNomeModel.class);
    }

    public List<RestauranteApenasNomeModel> toCollectionModel(List<Restaurante> restaurantes) {
        return restaurantes.stream()
                .map(restaurante -> toModel(restaurante))
                .collect(Collectors.toList());
    }
}