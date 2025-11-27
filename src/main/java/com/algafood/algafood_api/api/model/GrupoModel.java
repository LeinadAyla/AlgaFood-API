package com.algafood.algafood_api.api.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GrupoModel {

    private Long id;
    private String nome;

    // A lista de Permissões é opcional e pode ser adicionada aqui
    // Se você precisar incluir a lista de permissões no DTO do Grupo.
    // private List<PermissaoModel> permissoes; 
}