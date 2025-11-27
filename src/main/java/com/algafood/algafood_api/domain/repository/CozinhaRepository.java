package com.algafood.algafood_api.domain.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.algafood.algafood_api.domain.model.Cozinha;

@Repository
// MUDANÇA (5.18): Estende CustomJpaRepository em vez de JpaRepository
public interface CozinhaRepository extends CustomJpaRepository<Cozinha, Long> {

    // Método que agora incluirá 'IgnoreCase' para corresponder ao Controller e
    // buscar ignorando a caixa (case-insensitive search)
    List<Cozinha> findTodasByNomeContainingIgnoreCase(String nome);

    // Método que já deve existir para busca única por nome (Query Method)
    Optional<Cozinha> findByNome(String nome);

    // Método que já deve existir para checagem de existência (Query Method)
    boolean existsByNome(String nome);

    // Agora, CozinhaRepository herda:
    // - save(), findById(), findAll() (do JpaRepository via CustomJpaRepository)
    // - buscarPrimeiro() (customizado)
    // - detach() (customizado)
}