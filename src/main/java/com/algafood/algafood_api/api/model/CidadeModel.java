package com.algafood.algafood_api.api.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Schema(description = "Representação de uma cidade")
public class CidadeModel {

    @Schema(example = "1")
    private Long id;

    @Schema(example = "Uberlândia")
    private String nome;

    // Relacionamento com Estado: Usamos o EstadoModel para expor o nome do estado
    private EstadoModel estado;

}