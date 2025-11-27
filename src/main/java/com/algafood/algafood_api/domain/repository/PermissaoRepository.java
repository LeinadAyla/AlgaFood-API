package com.algafood.algafood_api.domain.repository;

import com.algafood.algafood_api.domain.model.Permissao; // <--- GARANTA ESTE IMPORT!

import org.springframework.stereotype.Repository;

// MUDANÇA (Feita no 5.18): Estende CustomJpaRepository
@Repository
public interface PermissaoRepository extends CustomJpaRepository<Permissao, Long> {

}