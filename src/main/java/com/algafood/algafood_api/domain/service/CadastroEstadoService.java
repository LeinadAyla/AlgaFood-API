package com.algafood.algafood_api.domain.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.algafood.algafood_api.domain.exception.EntidadeEmUsoException;
import com.algafood.algafood_api.domain.exception.EntidadeNaoEncontradaException; // NOVO IMPORT
import com.algafood.algafood_api.domain.model.Estado;
import com.algafood.algafood_api.domain.repository.EstadoRepository;

// REMOVER IMPORT: import com.algafood.algafood_api.domain.exception.EstadoNaoEncontradoException; 

@Service
public class CadastroEstadoService {

    private static final String MSG_ESTADO_NAO_ENCONTRADA
        = "Não existe um cadastro de estado com código %d"; // NOVA MENSAGEM GENÉRICA

    private static final String MSG_ESTADO_EM_USO = "Estado de código %d não pode ser removido, pois está em uso";

    @Autowired
    private EstadoRepository estadoRepository;

    @Transactional
    public Estado salvar(Estado estado) {
        return estadoRepository.save(estado);
    }

    @Transactional
    public void excluir(Long estadoId) {
        try {
            // Usa deleteById para otimizar, o 404 será pego no catch de EmptyResultDataAccessException
            estadoRepository.deleteById(estadoId);
            estadoRepository.flush();

        } catch (EmptyResultDataAccessException e) {
            // Lança a exceção GENÉRICA para ser tratada pelo ApiExceptionHandler (404)
            throw new EntidadeNaoEncontradaException(
                String.format(MSG_ESTADO_NAO_ENCONTRADA, estadoId));

        } catch (DataIntegrityViolationException e) {
            // O catch para EntidadeEmUsoException (409) continua o mesmo.
            throw new EntidadeEmUsoException(
                String.format(MSG_ESTADO_EM_USO, estadoId));
        }
    }

    // Método auxiliar para buscar no Controller (GET por ID e PUT)
    public Estado buscarOuFalhar(Long estadoId) {
        return estadoRepository.findById(estadoId)
            // Lança a exceção GENÉRICA (EntidadeNaoEncontradaException)
            .orElseThrow(() -> new EntidadeNaoEncontradaException(
                String.format(MSG_ESTADO_NAO_ENCONTRADA, estadoId)));
    }
}