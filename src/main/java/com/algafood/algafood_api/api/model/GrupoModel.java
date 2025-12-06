package com.algafood.algafood_api.api.model;

public class GrupoModel {

    private Long id;
    private String nome;

    // ===== Getters e Setters explícitos =====

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    // A lista de Permissões é opcional e pode ser adicionada aqui
    // private List<PermissaoModel> permissoes;
}
