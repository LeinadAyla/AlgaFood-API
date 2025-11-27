package com.algafood.algafood_api.domain.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.algafood.algafood_api.domain.model.Produto;
import com.algafood.algafood_api.domain.model.Restaurante;

@Repository
public interface ProdutoRepository extends JpaRepository<Produto, Long> {

    // Método customizado para buscar um produto dentro de um restaurante específico
    @Query("from Produto where restaurante.id = :restauranteId and id = :produtoId")
    Optional<Produto> findById(@Param("restauranteId") Long restauranteId, 
                               @Param("produtoId") Long produtoId);
    
    // Método para listar todos os produtos de um restaurante (opcionalmente apenas os ativos)
    List<Produto> findTodosByRestaurante(Restaurante restaurante);

    @Query("from Produto p where p.restaurante.id = :restauranteId and p.ativo = true")
    List<Produto> findAtivosByRestaurante(Long restauranteId);
}