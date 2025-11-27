package com.algafood.algafood_api.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

import java.util.Optional;

// @NoRepositoryBean informa ao Spring Data JPA que ele não deve instanciar
// um bean para essa interface, pois ela será apenas uma base para outras interfaces.
@NoRepositoryBean
public interface CustomJpaRepository<T, ID> extends JpaRepository<T, ID> {

    // Novo método que será implementado de forma customizada.
    // Ele busca o primeiro item, opcionalmente.
    Optional<T> buscarPrimeiro();

    // Novo método que será implementado de forma customizada.
    // Ele remove a entidade do contexto de persistência (EntityManager.detach()).
    void detach(T entity);

}