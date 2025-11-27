package com.algafood.algafood_api.domain.repository;

import java.util.Optional;

import jakarta.persistence.QueryHint; // Novo Import
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints; // Novo Import
import org.springframework.stereotype.Repository;

import com.algafood.algafood_api.domain.model.FotoProduto;

// Removida a referência a FotoProdutoQueries, já que ela não estava presente no 'cat'
@Repository
public interface FotoProdutoRepository extends JpaRepository<FotoProduto, Long> {

    /**
     * Busca FotoProduto garantindo:
     * - produto pertence ao restaurante
     * - PK é o produto_id (MapsId)
     * * 🚨 AJUSTE CRÍTICO: Adiciona QueryHint para desabilitar o cache, 
     * forçando a consulta a ir ao banco. Isso resolve o problema de timing do H2.
     */
    @QueryHints({
        @QueryHint(name = "org.hibernate.cacheable", value = "false")
    })
    @Query("""
        from FotoProduto fp
        where fp.produto.restaurante.id = :restauranteId
        and fp.produto.id = :produtoId
        """)
    Optional<FotoProduto> findByRestauranteIdAndProdutoId(
        Long restauranteId,
        Long produtoId
    );
}