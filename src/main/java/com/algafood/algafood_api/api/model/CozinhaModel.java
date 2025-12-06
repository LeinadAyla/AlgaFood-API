package com.algafood.algafood_api.api.model;

// DTO de SAÍDA: Representa a forma como a Cozinha é exposta na API.
public class CozinhaModel {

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
}
