package com.algafood.algafood_api.api.controller;

import com.algafood.algafood_api.api.openapi.model.ProblemModelOpenApi;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import jakarta.validation.Valid; // ⭐ NOVO IMPORT
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus; // ⭐ NOVO IMPORT
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping; // ⭐ NOVO IMPORT
import org.springframework.web.bind.annotation.RequestBody; // ⭐ NOVO IMPORT
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus; // ⭐ NOVO IMPORT
import org.springframework.web.bind.annotation.RestController;

import com.algafood.algafood_api.api.model.PedidoResumoModel;
import com.algafood.algafood_api.api.model.PedidoModel;
import com.algafood.algafood_api.api.model.input.PedidoInput; // ⭐ NOVO IMPORT
import com.algafood.algafood_api.domain.exception.EntidadeNaoEncontradaException; // ⭐ NOVO IMPORT
import com.algafood.algafood_api.domain.exception.NegocioException; // ⭐ NOVO IMPORT
import com.algafood.algafood_api.domain.filter.PedidoFilter;
import com.algafood.algafood_api.domain.model.Pedido;
import com.algafood.algafood_api.domain.model.Usuario; // ⭐ NOVO IMPORT
import com.algafood.algafood_api.domain.repository.PedidoRepository;
import com.algafood.algafood_api.domain.repository.UsuarioRepository; // ⭐ NOVO IMPORT
import com.algafood.algafood_api.domain.repository.spec.PedidoSpecs;
import com.algafood.algafood_api.domain.service.EmissaoPedidoService;
import com.algafood.algafood_api.core.web.PageableTranslator;
import com.google.common.collect.ImmutableMap;

import org.modelmapper.ModelMapper;

@RestController
@RequestMapping(value = "/pedidos")
public class PedidoController {

    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired
    private EmissaoPedidoService emissaoPedido;

    @Autowired
    private ModelMapper modelMapper;
    
    // ⭐ NOVO: Injeção do Repository para buscar Usuário (Simulação de usuário autenticado)
    @Autowired
    private UsuarioRepository usuarioRepository; 

    // Mapeia as propriedades públicas (DTO) para as internas (Entidade)
    private Map<String, String> getFieldsMapping() {
        return ImmutableMap.of(
            "codigo", "codigo",
            "restauranteNome", "restaurante.nome",
            "clienteNome", "cliente.nome",
            "valorTotal", "valorTotal",
            "dataCriacao", "dataCriacao"
        );
    }

    // --- 1. LISTAR PEDIDOS COM FILTRO E ORDENAÇÃO TRADUZIDA ---
    @GetMapping
    public Page<PedidoResumoModel> pesquisar(PedidoFilter filtro,
                                             @PageableDefault(size = 10) Pageable pageable) {

        // 1. Aplica a tradução do Pageable antes de passar para o repositório
        Pageable translatedPageable = PageableTranslator.translate(pageable, getFieldsMapping());

        Specification<Pedido> pedidoSpecification = PedidoSpecs.usandoFiltro(filtro);

        // 3. Busca no repositório com Specification e Pageable traduzido
        Page<Pedido> pedidosPage = pedidoRepository.findAll(pedidoSpecification, translatedPageable);

        // 4. Mapeia para o DTO de Saída (Resumo)
        return pedidosPage.map(this::toResumoModel);
    }

    // --- 2. BUSCAR PEDIDO POR CÓDIGO (GET /{codigo}) ---
    @GetMapping("/{codigoPedido}")
    public PedidoModel buscar(@PathVariable String codigoPedido) {
        Pedido pedido = emissaoPedido.buscarOuFalhar(codigoPedido);

        return toModel(pedido);
    }
    
    // --- 3. CADASTRAR PEDIDO (POST /pedidos) ---
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PedidoModel adicionar(@Valid @RequestBody PedidoInput pedidoInput) {
        try {
            // 1. Converte o DTO de entrada para a Entidade Pedido
            Pedido novoPedido = toDomainObject(pedidoInput);
            
            // 2. Define o cliente/usuário do pedido (Simulando o usuário autenticado, ID 1)
            Usuario cliente = usuarioRepository.findById(1L)
                .orElseThrow(() -> new NegocioException("Cliente com ID 1 não encontrado."));
            
            novoPedido.setCliente(cliente);

            // 3. Emite o pedido no Service (validação e preenchimento complexo)
            novoPedido = emissaoPedido.emitir(novoPedido);

            // 4. Converte a entidade salva para o DTO de Saída (PedidoModel)
            return toModel(novoPedido);

        } catch (EntidadeNaoEncontradaException e) {
            // Se o Service não encontrou Restaurante, FormaPagamento, Cidade ou Produto
            throw new NegocioException(e.getMessage(), e);
        }
    }

    // --- MÉTODOS DE CONVERSÃO MODELMAPPER ---

    private PedidoResumoModel toResumoModel(Pedido pedido) {
        return modelMapper.map(pedido, PedidoResumoModel.class);
    }

    private PedidoModel toModel(Pedido pedido) {
        return modelMapper.map(pedido, PedidoModel.class);
    }
    
    private Pedido toDomainObject(PedidoInput pedidoInput) {
        return modelMapper.map(pedidoInput, Pedido.class);
    }
}