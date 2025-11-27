package com.algafood.algafood_api.domain.repository.spec;

import java.math.BigDecimal;
import java.time.OffsetDateTime; // NOVO IMPORT

import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import com.algafood.algafood_api.domain.model.Restaurante;
import com.algafood.algafood_api.domain.model.filter.RestauranteFilter;

public class RestauranteSpecs {

    // Specification 1: Frete Grátis (taxaFrete <= 0) - MANTIDO
    public static Specification<Restaurante> comTaxaFreteGratis(BigDecimal taxa) {
        return (root, query, builder) ->
            builder.lessThanOrEqualTo(root.get("taxaFrete"), taxa);
    }

    // Specification 2: Nome Semelhante - MANTIDO
    public static Specification<Restaurante> comNomeSemelhante(String nome) {
        return (root, query, builder) ->
            builder.like(root.get("nome"), "%" + nome + "%");
    }

    // ⭐ MÉTODO USANDO FILTRO AJUSTADO COM NOVA RESTRIÇÃO
    public static Specification<Restaurante> usandoFiltro(RestauranteFilter filtro) {
        return (root, query, builder) -> {

            // Inicia com TRUE (que é o conjunction sem argumentos)
            var predicates = builder.conjunction();

            // Filtro por Nome
            if (StringUtils.hasText(filtro.getNome())) {
                predicates = builder.and(predicates,
                    builder.like(root.get("nome"), "%" + filtro.getNome() + "%"));
            }

            // Filtro por Taxa Frete Inicial
            if (filtro.getTaxaFreteInicial() != null) {
                predicates = builder.and(predicates,
                    builder.greaterThanOrEqualTo(root.get("taxaFrete"), filtro.getTaxaFreteInicial()));
            }

            // Filtro por Taxa Frete Final
            if (filtro.getTaxaFreteFinal() != null) {
                predicates = builder.and(predicates,
                    builder.lessThanOrEqualTo(root.get("taxaFrete"), filtro.getTaxaFreteFinal()));
            }
            
            // ⭐ NOVO FILTRO: Por Data de Abertura (Maior ou Igual)
            if (filtro.getDataAbertura() != null) {
                predicates = builder.and(predicates, 
                    builder.greaterThanOrEqualTo(root.get("dataAbertura"), filtro.getDataAbertura()));
            }

            return predicates;
        };
    }
}