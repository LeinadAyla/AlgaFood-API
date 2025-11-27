package com.algafood.algafood_api.core.web;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Order;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Classe responsável por traduzir as propriedades de ordenação de um Pageable
 * de nomes "públicos" (do DTO) para nomes "internos" (da Entidade JPA).
 */
public class PageableTranslator {

    // Recebe o Pageable original e um mapa com a tradução:
    // Chave (DTO): "restauranteNome"
    // Valor (Entidade): "restaurante.nome"
    public static Pageable translate(Pageable pageable, Map<String, String> fieldsMapping) {
        
        // 1. Pega as ordens de ordenação originais (ex: 'restauranteNome,ASC')
        List<Order> orders = pageable.getSort().stream()
                .filter(order -> fieldsMapping.containsKey(order.getProperty()))
                .map(order -> {
                    // 2. Traduz a propriedade usando o mapa
                    String translatedProperty = fieldsMapping.get(order.getProperty());
                    
                    // 3. Cria uma nova Order com a propriedade traduzida
                    return new Order(order.getDirection(), translatedProperty);
                })
                .collect(Collectors.toList());

        // 4. Se não houver ordens válidas ou traduzidas, retorna o Pageable original
        if (orders.isEmpty()) {
            return pageable;
        }

        // 5. Retorna um novo PageRequest (implementação de Pageable) com a nova lista de ordenações
        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by(orders));
    }

}