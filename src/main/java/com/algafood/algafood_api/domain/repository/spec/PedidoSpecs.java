package com.algafood.algafood_api.domain.repository.spec;

import java.util.ArrayList;

import jakarta.persistence.criteria.Predicate;

import org.springframework.data.jpa.domain.Specification;

import com.algafood.algafood_api.domain.model.Pedido;
import com.algafood.algafood_api.domain.filter.PedidoFilter; // Assumindo que PedidoFilter será criado

public class PedidoSpecs {

    // Specification genérica que recebe um PedidoFilter DTO e constrói a consulta
    public static Specification<Pedido> usandoFiltro(PedidoFilter filtro) {
        
        // Retorna a Specification
        return (root, query, builder) -> {
            
            // Corrige o problema N+1 na listagem de pedidos.
            // O JOIN FETCH deve ser aplicado no PedidoController, mas aqui garantimos que não haja duplicação
            // se o JOIN for feito na listagem. Se estiver paginando, o fetch só funciona no PedidoRepositoryImpl.
            if (Pedido.class.equals(query.getResultType())) {
                root.fetch("cliente");
                root.fetch("restaurante").fetch("cozinha");
            }
            
            var predicates = new ArrayList<Predicate>();

            // 1. FILTRAR POR RESTAURANTE ID
            if (filtro.getRestauranteId() != null) {
                // builder.equal(root.get("restaurante").get("id"), filtro.getRestauranteId())
                predicates.add(builder.equal(root.get("restaurante").get("id"), filtro.getRestauranteId()));
            }

            // 2. FILTRAR POR CLIENTE ID
            if (filtro.getClienteId() != null) {
                // builder.equal(root.get("cliente").get("id"), filtro.getClienteId())
                predicates.add(builder.equal(root.get("cliente").get("id"), filtro.getClienteId()));
            }

            // 3. FILTRAR POR DATA INICIAL
            if (filtro.getDataCriacaoInicio() != null) {
                // builder.greaterThanOrEqualTo(root.get("dataCriacao"), filtro.getDataCriacaoInicio())
                predicates.add(builder.greaterThanOrEqualTo(root.get("dataCriacao"), filtro.getDataCriacaoInicio()));
            }

            // 4. FILTRAR POR DATA FINAL
            if (filtro.getDataCriacaoFim() != null) {
                // builder.lessThanOrEqualTo(root.get("dataCriacao"), filtro.getDataCriacaoFim())
                predicates.add(builder.lessThanOrEqualTo(root.get("dataCriacao"), filtro.getDataCriacaoFim()));
            }

            // Combina todos os predicados com AND
            return builder.and(predicates.toArray(new Predicate[0]));
        };
    }
}