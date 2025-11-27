package com.algafood.algafood_api.controller;

import java.util.List;
import java.util.stream.Collectors;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.algafood.algafood_api.api.model.ProdutoModel; // DTO de Saída
import com.algafood.algafood_api.api.model.input.ProdutoInput; // DTO de Entrada
import com.algafood.algafood_api.domain.model.Produto;
import com.algafood.algafood_api.domain.model.Restaurante;
import com.algafood.algafood_api.domain.repository.ProdutoRepository;
import com.algafood.algafood_api.domain.service.CadastroProdutoService;
import com.algafood.algafood_api.domain.service.CadastroRestauranteService;

import org.modelmapper.ModelMapper;
import org.springframework.beans.BeanUtils;

// ⭐ Controller de sub-recurso: /restaurantes/{id}/produtos
@RestController
@RequestMapping("/restaurantes/{restauranteId}/produtos")
public class RestauranteProdutoController {

    @Autowired
    private ProdutoRepository produtoRepository;
    
    @Autowired
    private CadastroProdutoService cadastroProduto;
    
    @Autowired
    private CadastroRestauranteService cadastroRestaurante; // Para buscar o restaurante pai

    @Autowired
    private ModelMapper modelMapper;

    // 1. LISTAR PRODUTOS (Com filtro de Ativos)
    @GetMapping
    public List<ProdutoModel> listar(
            @PathVariable Long restauranteId, 
            @RequestParam(required = false) boolean incluirInativos) {
        
        // 1. Garante que o Restaurante existe
        Restaurante restaurante = cadastroRestaurante.buscarOuFalhar(restauranteId);
        
        List<Produto> todosProdutos;
        
        if (incluirInativos) {
            // Se incluirInativos for true, lista todos
            todosProdutos = produtoRepository.findTodosByRestaurante(restaurante);
        } else {
            // Senão, lista apenas os ativos (Query customizada no Repository)
            todosProdutos = produtoRepository.findAtivosByRestaurante(restauranteId);
        }
        
        return toCollectionModel(todosProdutos);
    }
    
    // 2. BUSCAR PRODUTO
    @GetMapping("/{produtoId}")
    public ProdutoModel buscar(@PathVariable Long restauranteId, @PathVariable Long produtoId) {
        // Usa o Service para buscar e lançar 404 se não for encontrado ou se o ID do restaurante não coincidir
        Produto produto = cadastroProduto.buscarOuFalhar(restauranteId, produtoId);
        
        return toModel(produto);
    }

    // 3. CADASTRAR PRODUTO
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProdutoModel adicionar(@PathVariable Long restauranteId, 
            @RequestBody @Valid ProdutoInput produtoInput) {
        
        // 1. Garante que o Restaurante existe
        Restaurante restaurante = cadastroRestaurante.buscarOuFalhar(restauranteId);
        
        // 2. Converte DTO de entrada para Entidade
        Produto produto = toDomainObject(produtoInput);
        
        // 3. Associa o produto ao restaurante
        produto.setRestaurante(restaurante);
        
        // 4. Salva no Service
        produto = cadastroProduto.salvar(produto);
        
        return toModel(produto);
    }

    // 4. ATUALIZAR PRODUTO
    @PutMapping("/{produtoId}")
    public ProdutoModel atualizar(@PathVariable Long restauranteId, @PathVariable Long produtoId, 
            @RequestBody @Valid ProdutoInput produtoInput) {
        
        // 1. Busca o produto existente, garantindo que ele pertence ao restaurante
        Produto produtoAtual = cadastroProduto.buscarOuFalhar(restauranteId, produtoId);
        
        // 2. Copia as propriedades do DTO de entrada para a Entidade existente
        // Não precisamos passar o ID do produto ou o restaurante
        // O ModelMapper faz a cópia, mas para maior controle, pode-se usar BeanUtils aqui.
        BeanUtils.copyProperties(produtoInput, produtoAtual, "id", "restaurante");
        
        // 3. Salva no Service (o restaurante pai já está associado)
        produtoAtual = cadastroProduto.salvar(produtoAtual);
        
        return toModel(produtoAtual);
    }
    
    // --- MÉTODOS DE CONVERSÃO MODELMAPPER ---
    
    private ProdutoModel toModel(Produto produto) {
        return modelMapper.map(produto, ProdutoModel.class);
    }
    
    private List<ProdutoModel> toCollectionModel(List<Produto> produtos) {
        return produtos.stream()
                .map(this::toModel)
                .collect(Collectors.toList());
    }
    
    private Produto toDomainObject(ProdutoInput produtoInput) {
        return modelMapper.map(produtoInput, Produto.class);
    }
}