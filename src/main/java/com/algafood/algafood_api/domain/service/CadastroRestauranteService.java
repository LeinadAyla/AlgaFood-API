package com.algafood.algafood_api.domain.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.algafood.algafood_api.domain.exception.CozinhaNaoEncontradaException;
import com.algafood.algafood_api.domain.exception.EntidadeEmUsoException;
import com.algafood.algafood_api.domain.exception.RestauranteNaoEncontradoException;
import com.algafood.algafood_api.domain.model.Cidade;
import com.algafood.algafood_api.domain.model.Cozinha;
import com.algafood.algafood_api.domain.model.FormaPagamento;
import com.algafood.algafood_api.domain.model.Restaurante;
import com.algafood.algafood_api.domain.model.Usuario;
import com.algafood.algafood_api.domain.repository.CozinhaRepository;
import com.algafood.algafood_api.domain.repository.RestauranteRepository;

@Service
public class CadastroRestauranteService {

    @Autowired
    private RestauranteRepository restauranteRepository;

    @Autowired
    private CozinhaRepository cozinhaRepository;

    @Autowired
    private CadastroCidadeService cidadeService;

    @Autowired
    private CadastroFormaPagamentoService formaPagamentoService;

    @Autowired
    private CadastroUsuarioService usuarioService;

    private static final String MSG_RESTAURANTE_EM_USO =
            "Restaurante de código %d não pode ser removido, pois está em uso";


    // MÉTODO SALVAR
    @Transactional
    public Restaurante salvar(Restaurante restaurante) {
        Long cozinhaId = restaurante.getCozinha().getId();

        Cozinha cozinha = cozinhaRepository.findById(cozinhaId)
            .orElseThrow(() -> new CozinhaNaoEncontradaException(
                String.format("Não existe um cadastro de cozinha com o código %d.", cozinhaId)));

        if (restaurante.getEndereco() != null) {
            Long cidadeId = restaurante.getEndereco().getCidade().getId();
            Cidade cidade = cidadeService.buscarOuFalhar(cidadeId);
            restaurante.getEndereco().setCidade(cidade);
        }

        restaurante.setCozinha(cozinha);
        return restauranteRepository.save(restaurante);
    }

    // MÉTODOS DE ATIVAÇÃO E INATIVAÇÃO (INDIVIDUAL)

    @Transactional
    public void ativar(Long restauranteId) {
        Restaurante restauranteAtual = buscarOuFalhar(restauranteId); // ESTE MÉTODO É RECLAMADO!
        restauranteAtual.ativar();
    }

    @Transactional
    public void inativar(Long restauranteId) {
        Restaurante restauranteAtual = buscarOuFalhar(restauranteId); // ESTE MÉTODO É RECLAMADO!
        restauranteAtual.inativar();
    }

    // MÉTODOS DE ATIVAÇÃO/INATIVAÇÃO EM MASSA (LISTA)
    @Transactional
    public void ativar(List<Long> restauranteIds) {
        restauranteIds.forEach(this::ativar);
    }

    @Transactional
    public void inativar(List<Long> restauranteIds) {
        restauranteIds.forEach(this::inativar);
    }

    // MÉTODO: Associar Forma de Pagamento
    @Transactional
    public void associarFormaPagamento(Long restauranteId, Long formaPagamentoId) {
        Restaurante restaurante = buscarOuFalhar(restauranteId); // ESTE MÉTODO É RECLAMADO!
        FormaPagamento formaPagamento = formaPagamentoService.buscarOuFalhar(formaPagamentoId);
        restaurante.adicionarFormaPagamento(formaPagamento);
    }

    // MÉTODO: Desassociar Forma de Pagamento
    @Transactional
    public void desassociarFormaPagamento(Long restauranteId, Long formaPagamentoId) {
        Restaurante restaurante = buscarOuFalhar(restauranteId); // ESTE MÉTODO É RECLAMADO!
        FormaPagamento formaPagamento = formaPagamentoService.buscarOuFalhar(formaPagamentoId);
        restaurante.removerFormaPagamento(formaPagamento);
    }

    // MÉTODO: Associar Usuário Responsável
    @Transactional
    public void associarResponsavel(Long restauranteId, Long usuarioId) {
        Restaurante restaurante = buscarOuFalhar(restauranteId); // ESTE MÉTODO É RECLAMADO!
        Usuario usuario = usuarioService.buscarOuFalhar(usuarioId);
        restaurante.adicionarResponsavel(usuario);
    }

    // MÉTODO: Desassociar Usuário Responsável
    @Transactional
    public void desassociarResponsavel(Long restauranteId, Long usuarioId) {
        Restaurante restaurante = buscarOuFalhar(restauranteId); // ESTE MÉTODO É RECLAMADO!
        Usuario usuario = usuarioService.buscarOuFalhar(usuarioId);
        restaurante.removerResponsavel(usuario);
    }


    // Método de Busca por Query Method (RECLAMADO NO CONTROLLER)
    public List<Restaurante> buscar(String nome, Long cozinhaId) {
        return restauranteRepository.findByNomeContainingAndCozinhaId(nome, cozinhaId);
    }

    // NOVO MÉTODO: BUSCA DINÂMICA CUSTOMIZADA (ESTAVA RECLAMADO E FOI REMOVIDO/COMENTADO)
    // O método find(...) foi substituído por findRestaurantes(..., Pageable pageable) no Repository,
    // cuja responsabilidade de Paginação pertence ao Controller/Recurso.
    /*
    public List<Restaurante> buscarDinamico(String nome, BigDecimal taxaFreteInicial, BigDecimal taxaFreteFinal) {
        return restauranteRepository.find(nome, taxaFreteInicial, taxaFreteFinal);
    }
    */

    // NOVO MÉTODO: BUSCA POR NAMED QUERY (RECLAMADO NO CONTROLLER)
    public List<Restaurante> buscarPorTaxaFreteExata(BigDecimal taxaFrete) {
        return restauranteRepository.findByTaxaFrete(taxaFrete);
    }

    // Método Excluir
    @Transactional
    public void excluir(Long restauranteId) {
        try {
            Restaurante restaurante = buscarOuFalhar(restauranteId); // ESTE MÉTODO É RECLAMADO!
            restauranteRepository.delete(restaurante);
            restauranteRepository.flush();

        } catch (DataIntegrityViolationException e) {
            throw new EntidadeEmUsoException(
                String.format(MSG_RESTAURANTE_EM_USO, restauranteId));
        }
    }

    // MÉTODO: Centraliza a lógica de busca e 404 (O MAIS RECLAMADO)
    public Restaurante buscarOuFalhar(Long restauranteId) {
        return restauranteRepository.findById(restauranteId)
            .orElseThrow(() -> new RestauranteNaoEncontradoException(restauranteId));
    }
}