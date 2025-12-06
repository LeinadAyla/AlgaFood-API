package com.algafood.algafood_api.api.model;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Representação de uma cidade")
public class CidadeModel {

    @Schema(example = "1")
    private Long id;

    @Schema(example = "Uberlândia")
    private String nome;

    // Relacionamento com Estado: Usamos o EstadoModel para expor o nome do estado
    private EstadoModel estado;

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

    public EstadoModel getEstado() {
        return estado;
    }

    public void setEstado(EstadoModel estado) {
        this.estado = estado;
    }
}
