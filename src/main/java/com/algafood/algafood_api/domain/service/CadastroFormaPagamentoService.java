package com.algafood.algafood_api.domain.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.algafood.algafood_api.domain.exception.EntidadeEmUsoException;
import com.algafood.algafood_api.domain.exception.FormaPagamentoNaoEncontradaException; // NOVO IMPORT
import com.algafood.algafood_api.domain.model.FormaPagamento;
import com.algafood.algafood_api.domain.repository.FormaPagamentoRepository;

@Service
public class CadastroFormaPagamentoService {

    @Autowired
    private FormaPagamentoRepository formaPagamentoRepository;

    private static final String MSG_FORMA_PAGAMENTO_EM_USO =
            "Forma de pagamento de código %d não pode ser removida, pois está em uso.";


    @Transactional
    public FormaPagamento salvar(FormaPagamento formaPagamento) {
        return formaPagamentoRepository.save(formaPagamento);
    }

    @Transactional
    public void excluir(Long formaPagamentoId) {
        try {
            // Tenta deletar pelo ID
            formaPagamentoRepository.deleteById(formaPagamentoId);

            // Força a execução para capturar DataIntegrityViolationException
            formaPagamentoRepository.flush();

        } catch (EmptyResultDataAccessException e) {
            // Lança 404 se o ID não for encontrado
            // AGORA USA A EXCEÇÃO ESPECÍFICA
            throw new FormaPagamentoNaoEncontradaException(formaPagamentoId);

        } catch (DataIntegrityViolationException e) {
            // Lança 409 se a entidade estiver em uso
            throw new EntidadeEmUsoException(
                String.format(MSG_FORMA_PAGAMENTO_EM_USO, formaPagamentoId));
        }
    }

    public FormaPagamento buscarOuFalhar(Long formaPagamentoId) {
        return formaPagamentoRepository.findById(formaPagamentoId)
            // AGORA USA A EXCEÇÃO ESPECÍFICA (404)
            .orElseThrow(() -> new FormaPagamentoNaoEncontradaException(formaPagamentoId));
    }
}