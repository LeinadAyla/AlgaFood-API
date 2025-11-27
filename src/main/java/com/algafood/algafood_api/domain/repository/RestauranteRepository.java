package com.algafood.algafood_api.domain.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import com.algafood.algafood_api.domain.model.Restaurante;

// Estende a interface CustomJpaRepository (que inclui JpaRepository)
// ✅ Removed RestauranteRepositoryQueries (Não existe mais)
// Estende JpaSpecificationExecutor (para métodos de busca por Specifications)
public interface RestauranteRepository
        extends CustomJpaRepository<Restaurante, Long>,
                JpaSpecificationExecutor<Restaurante> { // ⭐ REFERÊNCIA REMOVIDA AQUI!

    // SOBRESCRITA DO MÉTODO findAll PARA RESOLVER O PROBLEMA N+1 NA LISTAGEM
    // O JOIN FETCH garante que a Cozinha seja carregada no mesmo SELECT, evitando
    // uma consulta extra para cada restaurante.
    @Query("FROM Restaurante r JOIN FETCH r.cozinha")
    Page<Restaurante> findAll(Pageable pageable);

    // --- Métodos de Query Method ---

    // 1. Buscar restaurantes por taxa frete (usando AND/OR)
    List<Restaurante> findByTaxaFreteBetween(BigDecimal taxaInicial, BigDecimal taxaFinal);

    // 2. Buscar restaurantes por parte do nome E por ID da cozinha
    List<Restaurante> findByNomeContainingAndCozinhaId(String nome, Long cozinhaId);

    // 3. Buscar o primeiro restaurante por nome (limitando a busca a 1 resultado)
    Optional<Restaurante> findFirstRestauranteByNomeContaining(String nome);

    // 4. Retornar os Top 2 restaurantes pela taxa frete, ordenados pelo nome
    List<Restaurante> findTop2ByTaxaFreteLessThanEqualOrderByNomeDesc(BigDecimal taxaFrete);

    // 5. Verificar se existe um restaurante com nome específico
    boolean existsByNome(String nome);

    // ** Named Query **
    // O nome do método 'findByTaxaFrete' corresponde à Named Query: Restaurante.findByTaxaFrete
    List<Restaurante> findByTaxaFrete(BigDecimal taxaFrete);

    // O método 'findAll(Specification<Restaurante> spec)' é herdado do JpaSpecificationExecutor.
}