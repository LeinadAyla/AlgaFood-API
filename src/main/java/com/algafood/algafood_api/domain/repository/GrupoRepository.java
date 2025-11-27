package com.algafood.algafood_api.domain.repository;

import org.springframework.stereotype.Repository;

import com.algafood.algafood_api.domain.model.Grupo;

@Repository
public interface GrupoRepository extends CustomJpaRepository<Grupo, Long> {

    // Nenhuma consulta customizada é necessária no momento, mas podemos adicionar
    // métodos Query Method futuramente se a necessidade surgir.

}