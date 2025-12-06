package com.algafood.algafood_api.api;

import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

// O Jackson deve incluir apenas propriedades não nulas
@JsonInclude(Include.NON_NULL)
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

    // ===== Getters =====
    public Integer getStatus() { return status; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public String getType() { return type; }
    public String getTitle() { return title; }
    public String getDetail() { return detail; }
    public String getUserMessage() { return userMessage; }
    public String getInstance() { return instance; }
    public List<Field> getFields() { return fields; }

    // ===== Builder =====
    public static class ProblemBuilder {
        private final Problem problem = new Problem();

        public ProblemBuilder status(Integer status) { problem.status = status; return this; }
        public ProblemBuilder timestamp(LocalDateTime timestamp) { problem.timestamp = timestamp; return this; }
        public ProblemBuilder type(String type) { problem.type = type; return this; }
        public ProblemBuilder title(String title) { problem.title = title; return this; }
        public ProblemBuilder detail(String detail) { problem.detail = detail; return this; }
        public ProblemBuilder userMessage(String userMessage) { problem.userMessage = userMessage; return this; }
        public ProblemBuilder instance(String instance) { problem.instance = instance; return this; }
        public ProblemBuilder fields(List<Field> fields) { problem.fields = fields; return this; }

        public Problem build() { return problem; }
    }

    public static ProblemBuilder builder() { return new ProblemBuilder(); }

    // ===== Classe interna Field =====
    public static class Field {
        private String name;
        private String userMessage; // Mensagem específica do erro de validação

        public String getName() { return name; }
        public String getUserMessage() { return userMessage; }

        // Builder para Field
        public static class FieldBuilder {
            private final Field field = new Field();

            public FieldBuilder name(String name) { field.name = name; return this; }
            public FieldBuilder userMessage(String userMessage) { field.userMessage = userMessage; return this; }
            public Field build() { return field; }
        }

        public static FieldBuilder builder() { return new FieldBuilder(); }
    }
}
