package com.algafood.algafood_api.domain.repository;

import jakarta.persistence.EntityManager;
import org.springframework.data.jpa.repository.support.JpaEntityInformation;
import org.springframework.data.jpa.repository.support.SimpleJpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List; // 🛑 Novo Import
import java.util.Optional;

// Estende SimpleJpaRepository para herdar a implementação padrão
// dos métodos do JpaRepository
public class CustomJpaRepositoryImpl<T, ID> extends SimpleJpaRepository<T, ID>
        implements CustomJpaRepository<T, ID> {

    private final EntityManager manager;

    // O construtor é exigido pela superclasse SimpleJpaRepository
    public CustomJpaRepositoryImpl(JpaEntityInformation<T, ?> entityInformation,
            EntityManager entityManager) {
        super(entityInformation, entityManager);
        this.manager = entityManager;
    }

    // Implementação do método customizado buscarPrimeiro()
    @Override
    public Optional<T> buscarPrimeiro() {
        // Cria uma consulta JPQL para o primeiro elemento (LIMIT 1)
        String jpql = "from " + getDomainClass().getName();

        // 🛑 AJUSTE AQUI: Use getResultList().stream().findFirst() para evitar NoResultException
        List<T> lista = manager.createQuery(jpql, getDomainClass())
            .setMaxResults(1)
            .getResultList();

        return lista.stream().findFirst();
    }

    // Implementação do método customizado detach(T entity)
    @Override
    @Transactional
    public void detach(T entity) {
        // Usa o EntityManager para desanexar a entidade do contexto de persistência
        manager.detach(entity);
    }

}