// Conteúdo para src/main/java/com/algafood/algafood_api/domain/model/FormaPagamento.java

package com.algafood.algafood_api.domain.model;

import java.util.HashSet; // ⭐ Importação necessária
import java.util.Set; // ⭐ Importação necessária

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany; // ⭐ Importação necessária
import jakarta.persistence.Table;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data // Gera Getters, Setters, toString, hashCode e equals
@EqualsAndHashCode(onlyExplicitlyIncluded = true) // Gera hashCode e equals apenas com os campos marcados
@Entity
@Table(name = "forma_pagamento") // CORREÇÃO DE MAPEAMENTO
public class FormaPagamento {

    @EqualsAndHashCode.Include
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String descricao;

    // ⭐ NOVO: Mapeamento Many-to-Many com Restaurante (lado inverso)
    // O nome da propriedade deve ser o nome da coleção na classe Restaurante.java
    @ManyToMany(mappedBy = "formasPagamento") 
    private Set<Restaurante> restaurantes = new HashSet<>();

    // Você pode adicionar um campo para a data de atualização
    // @UpdateTimestamp
    // private OffsetDateTime dataAtualizacao;

}