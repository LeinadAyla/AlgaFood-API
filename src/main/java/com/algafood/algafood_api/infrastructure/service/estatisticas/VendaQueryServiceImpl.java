package com.algafood.algafood_api.infrastructure.service.estatisticas;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.Predicate;

import org.springframework.stereotype.Service;

import com.algafood.algafood_api.domain.filter.VendaDiariaFilter;
import com.algafood.algafood_api.domain.model.Pedido;
import com.algafood.algafood_api.domain.model.StatusPedido;
import com.algafood.algafood_api.domain.model.dto.VendaDiaria;
import com.algafood.algafood_api.domain.service.estatisticas.VendaQueryService;

@Service
public class VendaQueryServiceImpl implements VendaQueryService {

    @PersistenceContext
    private EntityManager manager;

    @Override
    public List<VendaDiaria> consultarVendasDiarias(VendaDiariaFilter filtro, String timeOffset) {

        var builder = manager.getCriteriaBuilder();
        var query = builder.createQuery(VendaDiaria.class);
        var root = query.from(Pedido.class);

        var predicates = new ArrayList<Predicate>();
        
        // 1. Extrai o offset de hora. Ex: "+00:00" -> 0, "-03:00" -> -3
        String offsetValue = timeOffset.substring(0, timeOffset.indexOf(':'));
        Integer offsetHours = Integer.valueOf(offsetValue);
        
        // 2. Cria a função de data com offset usando 'dateadd' (registrado no H2CustomDialect)
        // Isso resolve o erro de 'TEMPORAL_UNIT' ao usar a função nativa do H2.
        // Sintaxe que o Hibernate irá gerar (H2): DATEADD('HOUR', -3, data_criacao)
        var functionDataCriacaoComOffset = builder.function(
            "dateadd", // Nome da função registrada no Dialect
            root.get("dataCriacao").getJavaType(), // Tipo de retorno esperado (Date/Temporal)
            builder.literal("HOUR"), // Unidade: literal String
            builder.literal(offsetHours), // O valor do offset (Integer)
            root.get("dataCriacao") // A data original
        );

        // 3. Cria a função de formatação para agrupamento usando 'formatdatetime' (registrado no H2CustomDialect)
        // Sintaxe que o Hibernate irá gerar (H2): FORMATDATETIME(dataComOffset, '%Y-%M-%d')
        var functionDataFormatada = builder.function(
            "formatdatetime", // Nome da função registrada no Dialect
            String.class,
            functionDataCriacaoComOffset,
            builder.literal("%Y-%M-%d") // Formato H2: Ano-Mês-Dia
        );

        // 4. Define a Seleção (SELECT)
        var selection = builder.construct(VendaDiaria.class,
            functionDataFormatada.as(String.class), // Casting explícito para String
            builder.count(root.get("id")),
            builder.sum(root.get("valorTotal"))
        );

        // 5. Adicionar Filtros (WHERE)
        if (filtro.getRestauranteId() != null) {
            predicates.add(builder.equal(root.get("restaurante").get("id"), filtro.getRestauranteId()));
        }

        if (filtro.getDataCriacaoInicio() != null) {
            predicates.add(builder.greaterThanOrEqualTo(root.get("dataCriacao"), filtro.getDataCriacaoInicio()));
        }

        if (filtro.getDataCriacaoFim() != null) {
            predicates.add(builder.lessThanOrEqualTo(root.get("dataCriacao"), filtro.getDataCriacaoFim()));
        }

        // Apenas pedidos CONFIRMADOS e ENTREGUES
        predicates.add(root.get("status").in(StatusPedido.CONFIRMADO, StatusPedido.ENTREGUE));

        query.select(selection);
        query.where(predicates.toArray(new Predicate[0]));
        query.groupBy(functionDataFormatada);
        query.orderBy(builder.asc(functionDataFormatada));

        return manager.createQuery(query).getResultList();
    }
}