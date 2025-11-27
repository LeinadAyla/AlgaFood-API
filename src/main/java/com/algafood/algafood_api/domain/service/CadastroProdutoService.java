package com.algafood.algafood_api.domain.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.algafood.algafood_api.domain.exception.ProdutoNaoEncontradoException;
import com.algafood.algafood_api.domain.model.Produto;
import com.algafood.algafood_api.domain.repository.ProdutoRepository;
import com.algafood.algafood_api.domain.repository.RestauranteRepository;
import com.algafood.algafood_api.domain.model.Restaurante; // Necessário para buscar

@Service
public class CadastroProdutoService {

    @Autowired
    private ProdutoRepository produtoRepository;
    
    @Autowired
    private RestauranteRepository restauranteRepository; // Opcional, mas útil para validações

    // Método para buscar ou falhar (útil para Controller)
    public Produto buscarOuFalhar(Long restauranteId, Long produtoId) {
        // Usa o método do JpaRepository (findById) para buscar por ID,
        // garantindo que o produto pertença ao restaurante correto.
        return produtoRepository.findById(restauranteId, produtoId)
            .orElseThrow(() -> new ProdutoNaoEncontradoException(produtoId, restauranteId));
    }

    @Transactional
    public Produto salvar(Produto produto) {
        // Não é necessário validar o Restaurante aqui, 
        // pois o Controller garantirá que ele existe.
        return produtoRepository.save(produto);
    }
}