package com.algafood.algafood_api.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

// Importar o DTO e o Assembler corretos
import com.algafood.algafood_api.api.assembler.FormaPagamentoModelAssembler;
import com.algafood.algafood_api.api.model.FormaPagamentoModel;
import com.algafood.algafood_api.domain.model.Restaurante;
import com.algafood.algafood_api.domain.service.CadastroRestauranteService;

@RestController
// Mapeamento base para o sub-recurso
@RequestMapping("/restaurantes/{restauranteId}/formas-pagamento")
public class RestauranteFormaPagamentoController {

    @Autowired
    private CadastroRestauranteService cadastroRestaurante;

    // Assumindo que você tem um Assembler para FormaPagamentoModel
    @Autowired
    private FormaPagamentoModelAssembler formaPagamentoModelAssembler;

    // 1. GET /restaurantes/{restauranteId}/formas-pagamento (Listar)
    @GetMapping
    public List<FormaPagamentoModel> listar(@PathVariable Long restauranteId) {
        // 1. Busca o Restaurante (lança 404 se não existir)
        Restaurante restaurante = cadastroRestaurante.buscarOuFalhar(restauranteId);

        // 2. Converte a coleção de Formas de Pagamento do restaurante para DTO
        // Note: Retornamos List<FormaPagamentoModel> pois é um sub-recurso.
        return formaPagamentoModelAssembler.toCollectionModel(restaurante.getFormasPagamento());
    }

    // 2. PUT /restaurantes/{restauranteId}/formas-pagamento/{formaPagamentoId} (Associar)
    @PutMapping("/{formaPagamentoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void associar(@PathVariable Long restauranteId, @PathVariable Long formaPagamentoId) {
        cadastroRestaurante.associarFormaPagamento(restauranteId, formaPagamentoId);
    }

    // 3. DELETE /restaurantes/{restauranteId}/formas-pagamento/{formaPagamentoId} (Desassociar)
    @DeleteMapping("/{formaPagamentoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desassociar(@PathVariable Long restauranteId, @PathVariable Long formaPagamentoId) {
        cadastroRestaurante.desassociarFormaPagamento(restauranteId, formaPagamentoId);
    }
}