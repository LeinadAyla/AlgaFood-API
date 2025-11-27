package com.algafood.algafood_api.api.model;

import java.time.OffsetDateTime;
import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UsuarioModel {

    private Long id;
    private String nome;
    private String email;
    // Note que a SENHA NUNCA é incluída no DTO de saída (UsuarioModel)
    
    private OffsetDateTime dataCadastro;
    
    // Você pode incluir a lista de Grupos (ou apenas o resumo deles)
    // Assumindo que você terá um GrupoModel para representação
    // private List<GrupoModel> grupos; 
}