package com.algafood.algafood_api.domain.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.algafood.algafood_api.domain.exception.EntidadeEmUsoException;
import com.algafood.algafood_api.domain.exception.GrupoNaoEncontradoException;
import com.algafood.algafood_api.domain.model.Grupo;
import com.algafood.algafood_api.domain.model.Permissao; // ⭐ NOVO IMPORT
import com.algafood.algafood_api.domain.repository.GrupoRepository;

@Service
public class CadastroGrupoService {

    @Autowired
    private GrupoRepository grupoRepository;

    // ⭐ NOVO: Injeção do Service de Permissão
    @Autowired
    private CadastroPermissaoService cadastroPermissao;

    private static final String MSG_GRUPO_EM_USO =
            "Grupo de código %d não pode ser removido, pois está em uso.";

    @Transactional
    public Grupo salvar(Grupo grupo) {
        return grupoRepository.save(grupo);
    }

    @Transactional
    public void excluir(Long grupoId) {
        // ... (Implementação de exclusão mantida)
        try {
            grupoRepository.deleteById(grupoId);
            grupoRepository.flush();
        } catch (EmptyResultDataAccessException e) {
            throw new GrupoNaoEncontradoException(grupoId);
        } catch (DataIntegrityViolationException e) {
            throw new EntidadeEmUsoException(
                String.format(MSG_GRUPO_EM_USO, grupoId));
        }
    }
    
    // ⭐ NOVO MÉTODO: Associar Permissão
    @Transactional
    public void associarPermissao(Long grupoId, Long permissaoId) {
        // 1. Busca os recursos (lança 404 se não encontrar)
        Grupo grupo = buscarOuFalhar(grupoId);
        Permissao permissao = cadastroPermissao.buscarOuFalhar(permissaoId);
        
        // 2. Adiciona a Permissão à coleção (lógica na entidade Grupo.java)
        grupo.adicionarPermissao(permissao);
    }

    // ⭐ NOVO MÉTODO: Desassociar Permissão
    @Transactional
    public void desassociarPermissao(Long grupoId, Long permissaoId) {
        // 1. Busca os recursos (lança 404 se não encontrar)
        Grupo grupo = buscarOuFalhar(grupoId);
        Permissao permissao = cadastroPermissao.buscarOuFalhar(permissaoId);
        
        // 2. Remove a Permissão da coleção (lógica na entidade Grupo.java)
        grupo.removerPermissao(permissao);
    }
    
    // MÉTODO BUSCAR OU FALHAR (Mantido)
    public Grupo buscarOuFalhar(Long grupoId) {
        return grupoRepository.findById(grupoId)
            .orElseThrow(() -> new GrupoNaoEncontradoException(grupoId));
    }
}