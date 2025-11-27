package com.algafood.algafood_api.api.assembler;

import com.algafood.algafood_api.api.model.EstadoModel;
import com.algafood.algafood_api.domain.model.Estado;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class EstadoModelAssembler {

    public EstadoModel toModel(Estado estado) {
        EstadoModel estadoModel = new EstadoModel();
        estadoModel.setId(estado.getId());
        estadoModel.setNome(estado.getNome());
        return estadoModel;
    }

    public List<EstadoModel> toCollectionModel(List<Estado> estados) {
        return estados.stream()
                .map(this::toModel)
                .collect(Collectors.toList());
    }
}