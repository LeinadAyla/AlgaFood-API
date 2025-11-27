package com.algafood.algafood_api.domain.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.algafood.algafood_api.domain.model.Cozinha;
import com.algafood.algafood_api.domain.repository.CozinhaRepository;
import com.algafood.algafood_api.domain.exception.CozinhaNaoEncontradaException;
import com.algafood.algafood_api.domain.exception.EntidadeNaoEncontradaException; // Manter por enquanto, se outros usarem
import com.algafood.algafood_api.domain.exception.EntidadeEmUsoException;

@Service
public class CadastroCozinhaService {

    private static final String MSG_COZINHA_EM_USO =
            "Cozinha de código %d não pode ser removida, pois está em uso";

    @Autowired
    private CozinhaRepository cozinhaRepository;


    // 1. Método de Salvar
    @Transactional // Garante que a operação seja atômica
    public Cozinha salvar(Cozinha cozinha) {
        return cozinhaRepository.save(cozinha);
    }

    // 2. Método de Remover com Tratamento de Erro (AGORA COM BUSCA PRÉVIA)
    @Transactional
    public void excluir(Long cozinhaId) {
        try {
            // 1. BUSCA PRÉVIA: Se não encontrar, o buscarOuFalhar lança CozinhaNaoEncontradaException (404)
            Cozinha cozinha = buscarOuFalhar(cozinhaId);
            
            // 2. Deleta a instância encontrada
            cozinhaRepository.delete(cozinha); 

            // 3. Força a execução da operação no banco para capturar o DataIntegrityViolationException
            cozinhaRepository.flush();

        } catch (DataIntegrityViolationException e) {
            // 4. Captura o erro de Foreign Key (entidade em uso) e lança 409
            throw new EntidadeEmUsoException(
                    String.format(MSG_COZINHA_EM_USO, cozinhaId));
        }
    }

    // MÉTODO AUXILIAR PARA BUSCAR E TRATAR 404
    public Cozinha buscarOuFalhar(Long cozinhaId) {
        return cozinhaRepository.findById(cozinhaId)
                // Usa a exceção específica (404)
                .orElseThrow(() -> new CozinhaNaoEncontradaException(cozinhaId));
    }
}