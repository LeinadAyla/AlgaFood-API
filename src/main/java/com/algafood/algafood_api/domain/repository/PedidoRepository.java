package com.algafood.algafood_api.domain.repository;

import java.util.List; // NOVO IMPORT
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.algafood.algafood_api.domain.model.Pedido;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Long>, JpaSpecificationExecutor<Pedido> {

    // ⭐ CORREÇÃO DE ERRO SQL/N+1 (Para o endpoint /pedidos):
    // Sobrescrita do findAll para garantir o JOIN FETCH dos principais relacionamentos,
    // o que resolve o problema de N+1 (Lazy Loading) e força o mapeamento correto das colunas
    // (já corrigido em Restaurante.java).
    @Query("SELECT p FROM Pedido p "
            + "JOIN FETCH p.restaurante r " // Carrega Restaurante
            + "JOIN FETCH p.cliente c " // Carrega Cliente/Usuário
            + "JOIN FETCH p.formaPagamento") // Carrega Forma de Pagamento
    List<Pedido> findAll();
    
    /*
     * Sobrescrita do método findByCodigo para buscar um único pedido pelo código
     * (UUID exposto na API). O JOIN FETCH garante que cliente, restaurante e
     * cozinha sejam carregados em uma única consulta, resolvendo o problema N+1.
     * Note que no JPQL não usamos a palavra chave 'SELECT'.
     */
    @Query("FROM Pedido p JOIN FETCH p.cliente c JOIN FETCH p.restaurante r JOIN FETCH r.cozinha co WHERE p.codigo = :codigo")
    Optional<Pedido> findByCodigo(String codigo);

    // O método findAll(Specification<T> spec) é herdado do JpaSpecificationExecutor.
    // Ele será usado para listar pedidos com filtro dinâmico.
}