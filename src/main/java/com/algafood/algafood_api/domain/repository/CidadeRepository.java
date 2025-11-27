package com.algafood.algafood_api.domain.repository;

import com.algafood.algafood_api.domain.model.Cidade;

// MUDANÇA: Estende CustomJpaRepository
public interface CidadeRepository extends CustomJpaRepository<Cidade, Long> {

}