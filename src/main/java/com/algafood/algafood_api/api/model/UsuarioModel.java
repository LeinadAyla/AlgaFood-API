package com.algafood.algafood_api.api.model;

import java.time.OffsetDateTime;

public class UsuarioModel {

    private Long id;
    private String nome;
    private String email;
    // Note que a SENHA NUNCA é incluída no DTO de saída (UsuarioModel)

    private OffsetDateTime dataCadastro;

    // Você pode incluir a lista de Grupos (ou apenas o resumo deles)
    // Assumindo que você terá um GrupoModel para representação
    // private List<GrupoModel> grupos;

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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public OffsetDateTime getDataCadastro() {
        return dataCadastro;
    }

    public void setDataCadastro(OffsetDateTime dataCadastro) {
        this.dataCadastro = dataCadastro;
    }
}
