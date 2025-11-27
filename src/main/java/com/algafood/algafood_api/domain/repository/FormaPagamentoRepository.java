package com.algafood.algafood_api.domain.repository;

import com.algafood.algafood_api.domain.model.FormaPagamento;
import java.util.Optional;

// MUDANÇA: Estende CustomJpaRepository e adiciona método findByDescricao
public interface FormaPagamentoRepository extends CustomJpaRepository<FormaPagamento, Long> {
    Optional<FormaPagamento> findByDescricao(String descricao);
}
