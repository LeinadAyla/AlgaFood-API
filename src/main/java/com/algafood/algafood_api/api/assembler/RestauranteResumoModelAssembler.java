// src/main/java/com/algafood/algafood_api/api/assembler/RestauranteResumoModelAssembler.java

package com.algafood.algafood_api.api.assembler;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.algafood.algafood_api.api.model.RestauranteResumoModel;
import com.algafood.algafood_api.domain.model.Restaurante;

@Component
public class RestauranteResumoModelAssembler {

    @Autowired
    private ModelMapper modelMapper;

    public RestauranteResumoModel toModel(Restaurante restaurante) {
        return modelMapper.map(restaurante, RestauranteResumoModel.class);
    }

    public List<RestauranteResumoModel> toCollectionModel(List<Restaurante> restaurantes) {
        return restaurantes.stream()
                .map(restaurante -> toModel(restaurante))
                .collect(Collectors.toList());
    }
}