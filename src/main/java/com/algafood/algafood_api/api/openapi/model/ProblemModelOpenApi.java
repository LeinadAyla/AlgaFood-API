package com.algafood.algafood_api.api.openapi.model;

import java.time.LocalDateTime;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "Problem", description = "Representação de erro padronizado")
public class ProblemModelOpenApi {

    @Schema(example = "400")
    private Integer status;

    @Schema(example = "2025-11-26T22:44:00")
    private LocalDateTime timestamp;

    @Schema(example = "https://algafood.com.br/erros/dados-invalidos")
    private String type;

    @Schema(example = "Dados inválidos")
    private String title;

    @Schema(example = "Um ou mais campos estão inválidos.")
    private String detail;

    @Schema(example = "Verifique os campos e tente novamente.")
    private String userMessage;

    private List<Field> fields;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(name = "Field", description = "Erro de validação em um campo")
    public static class Field {
        @Schema(example = "nome")
        private String name;

        @Schema(example = "não pode ser nulo")
        private String userMessage;
    }
}
