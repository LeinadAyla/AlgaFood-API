package com.algafood.algafood_api.api;

import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import lombok.AllArgsConstructor; // NOVO: Adicionado para construtor com todos os argumentos
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;  // NOVO: Adicionado para construtor sem argumentos

// O Jackson deve incluir apenas propriedades não nulas
@JsonInclude(Include.NON_NULL)
@Getter
@Builder
@AllArgsConstructor // Necessário para o @Builder e bom para a documentação
@NoArgsConstructor  // CRÍTICO: Necessário para o SpringDoc e Jackson instanciarem
public class Problem {

    private Integer status;
    private LocalDateTime timestamp;
    private String type;
    private String title;
    private String detail;
    private String userMessage; // Mensagem amigável para o usuário
    private String instance;

    // Lista de objetos que representam os erros de validação de campos
    private List<Field> fields;

    // Classe interna para representar um campo com erro de validação
    @Getter
    @Builder
    @AllArgsConstructor // Necessário para o @Builder e bom para a documentação
    @NoArgsConstructor  // CRÍTICO: Necessário para o SpringDoc e Jackson instanciarem
    public static class Field {

        private String name;
        private String userMessage; // Mensagem específica do erro de validação
    }
}