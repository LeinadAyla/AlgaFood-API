package com.algafood.algafood_api.infrastructure.repository.spec;

import org.springframework.data.jpa.domain.Specification;

// Specification genérica para buscar um campo exato
public class CustomSpecification {
    
    // Retorna uma Specification que verifica se o campo tem um valor igual ao esperado
    public static <T> Specification<T> igual(String propriedade, Object valor) {
        return (root, query, builder) -> {
            return builder.equal(root.get(propriedade), valor);
        };
    }
}