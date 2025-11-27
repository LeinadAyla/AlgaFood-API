package com.algafood.algafood_api.domain.repository;

import com.algafood.algafood_api.domain.model.Estado;
import java.util.Optional;

// MUDANÇA: Estende CustomJpaRepository e adiciona método findByNome
public interface EstadoRepository extends CustomJpaRepository<Estado, Long> {
    Optional<Estado> findByNome(String nome);
}
