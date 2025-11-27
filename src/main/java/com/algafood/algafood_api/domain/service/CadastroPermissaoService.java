package com.algafood.algafood_api.domain.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.algafood.algafood_api.domain.exception.PermissaoNaoEncontradaException;
import com.algafood.algafood_api.domain.model.Permissao;
import com.algafood.algafood_api.domain.repository.PermissaoRepository;

@Service
public class CadastroPermissaoService {

    @Autowired
    private PermissaoRepository permissaoRepository;

    // Métodos salvar e excluir omitidos por brevidade, focando no essencial
    
    // Método que buscamos para o relacionamento Many-to-Many
    public Permissao buscarOuFalhar(Long permissaoId) {
        return permissaoRepository.findById(permissaoId)
            .orElseThrow(() -> new PermissaoNaoEncontradaException(permissaoId));
    }
}