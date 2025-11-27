package com.algafood.algafood_api.domain.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.algafood.algafood_api.domain.exception.CidadeNaoEncontradaException;
import com.algafood.algafood_api.domain.exception.EntidadeEmUsoException;
import com.algafood.algafood_api.domain.model.Cidade;
import com.algafood.algafood_api.domain.model.Estado;
import com.algafood.algafood_api.domain.repository.CidadeRepository;

@Service
public class CadastroCidadeService {

    private static final String MSG_CIDADE_EM_USO
        = "Cidade de código %d não pode ser removida, pois está em uso";

    @Autowired
    private CidadeRepository cidadeRepository;

    @Autowired
    private CadastroEstadoService cadastroEstado; // Ajuste: Injetando o Service

    @Transactional
    public Cidade salvar(Cidade cidade) {
        Long estadoId = cidade.getEstado().getId();

        // 1. Usa o Service de Estado para buscar ou falhar (garantindo o 404)
        Estado estado = cadastroEstado.buscarOuFalhar(estadoId);

        // 2. Associa o Estado encontrado à Cidade
        cidade.setEstado(estado);

        // 3. Salva a Cidade
        return cidadeRepository.save(cidade);
    }

    @Transactional
    public void excluir(Long cidadeId) {
        try {
            // Usa buscarOuFalhar para garantir que o 404 será lançado se não existir
            Cidade cidade = buscarOuFalhar(cidadeId);
            
            cidadeRepository.delete(cidade);
            cidadeRepository.flush(); // Executa a operação imediatamente para capturar DataIntegrityViolationException

        } catch (DataIntegrityViolationException e) {
            // Se estiver em uso, lança 409
            throw new EntidadeEmUsoException(
                    String.format(MSG_CIDADE_EM_USO, cidadeId));
        }
    }

    // Método auxiliar para buscar uma cidade ou lançar exceção 404 customizada
    public Cidade buscarOuFalhar(Long cidadeId) {
        return cidadeRepository.findById(cidadeId)
            .orElseThrow(() -> new CidadeNaoEncontradaException(cidadeId));
    }
}