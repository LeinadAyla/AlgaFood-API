package com.algafood.algafood_api.controller;

import java.util.List;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.algafood.algafood_api.domain.model.FormaPagamento;
import com.algafood.algafood_api.domain.repository.FormaPagamentoRepository;
import com.algafood.algafood_api.domain.service.CadastroFormaPagamentoService;

@RestController
@RequestMapping("/formas-pagamento")
public class FormaPagamentoController {

    @Autowired
    private FormaPagamentoRepository formaPagamentoRepository;
    
    @Autowired
    private CadastroFormaPagamentoService cadastroFormaPagamento;

    @GetMapping
    public List<FormaPagamento> listar() {
        return formaPagamentoRepository.findAll();
    }

    @GetMapping("/{formaPagamentoId}")
    public FormaPagamento buscar(@PathVariable Long formaPagamentoId) {
        // Usa o Service para buscar ou lançar 404
        return cadastroFormaPagamento.buscarOuFalhar(formaPagamentoId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FormaPagamento adicionar(@RequestBody FormaPagamento formaPagamento) {
        return cadastroFormaPagamento.salvar(formaPagamento);
    }

    @PutMapping("/{formaPagamentoId}")
    public FormaPagamento atualizar(@PathVariable Long formaPagamentoId,
            @RequestBody FormaPagamento formaPagamento) {
        
        // 1. Busca a entidade existente. Se não encontrar, Service lança 404.
        FormaPagamento formaPagamentoAtual = cadastroFormaPagamento.buscarOuFalhar(formaPagamentoId);
        
        // 2. Copia as propriedades (ignora o ID)
        BeanUtils.copyProperties(formaPagamento, formaPagamentoAtual, "id");
        
        // 3. Salva
        return cadastroFormaPagamento.salvar(formaPagamentoAtual);
    }

    @DeleteMapping("/{formaPagamentoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(@PathVariable Long formaPagamentoId) {
        // Service trata 404 (não encontrado) e 409 (em uso)
        cadastroFormaPagamento.excluir(formaPagamentoId);
    }
}