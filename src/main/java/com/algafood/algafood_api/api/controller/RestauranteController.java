package com.algafood.algafood_api.api.controller;

import com.algafood.algafood_api.api.openapi.model.ProblemModelOpenApi;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.jpa.domain.Specification; // NOVO IMPORT
import org.springframework.http.HttpStatus;
import org.springframework.util.ReflectionUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.validation.Valid;

// Imports de Assemblers e DTOs
import com.algafood.algafood_api.api.assembler.RestauranteModelAssembler;
import com.algafood.algafood_api.api.assembler.RestauranteResumoModelAssembler;
import com.algafood.algafood_api.api.assembler.RestauranteApenasNomeModelAssembler;
import com.algafood.algafood_api.api.disassembler.RestauranteInputDisassembler; // IMPORT CORRIGIDO
import com.algafood.algafood_api.api.model.RestauranteModel;
import com.algafood.algafood_api.api.model.RestauranteResumoModel;
import com.algafood.algafood_api.api.model.RestauranteApenasNomeModel;
import com.algafood.algafood_api.api.model.input.RestauranteInput;
import com.algafood.algafood_api.domain.exception.CozinhaNaoEncontradaException;
import com.algafood.algafood_api.domain.exception.NegocioException;
import com.algafood.algafood_api.domain.model.Restaurante;
import com.algafood.algafood_api.domain.model.filter.RestauranteFilter; // NOVO IMPORT ADICIONADO
import com.algafood.algafood_api.domain.repository.RestauranteRepository;
import com.algafood.algafood_api.domain.repository.spec.RestauranteSpecs; // NOVO IMPORT para Specifications
import com.algafood.algafood_api.domain.service.CadastroRestauranteService;

@RestController
@RequestMapping(value = "/restaurantes")
public class RestauranteController {

    @Autowired
    private RestauranteRepository restauranteRepository;

    @Autowired
    private CadastroRestauranteService cadastroRestaurante;

    @Autowired
    private RestauranteModelAssembler restauranteModelAssembler;

    @Autowired
    private RestauranteResumoModelAssembler restauranteResumoModelAssembler;

    // INJEÇÃO DO NOVO ASSEMBLER (APENAS NOME)
    @Autowired
    private RestauranteApenasNomeModelAssembler restauranteApenasNomeModelAssembler;

    @Autowired
    private RestauranteInputDisassembler restauranteInputDisassembler; // INJEÇÃO CORRIGIDA

    @Autowired
    private ModelMapper modelMapper;

    // 1. GET /restaurantes (Listar com Paginação e Projeção Dinâmica)
    @GetMapping
    public Page<?> listar(@PageableDefault(size = 10) Pageable pageable,
                            @RequestParam(required = false) String projecao) {

        // Chama o método findAll(Pageable) herdado do JpaRepository (agora com JOIN FETCH)
        Page<Restaurante> restaurantesPage = restauranteRepository.findAll(pageable);

        // Lógica de Projeção Dinâmica
        if ("apenas-nome".equals(projecao)) {
            // Retorna DTO Apenas Nome (Page<RestauranteApenasNomeModel>)
            return restaurantesPage.map(restaurante -> restauranteApenasNomeModelAssembler.toModel(restaurante));
        }

        // Padrão: Retorna DTO Resumido (Page<RestauranteResumoModel>)
        return restaurantesPage.map(restaurante -> restauranteResumoModelAssembler.toModel(restaurante));
    }

    // Método auxiliar para retornar o RestauranteModel original
    // Este método permite que a listagem de Restaurantes use o DTO COMPLETO se necessário.
    @GetMapping(params = "projecao=completa")
    public Page<RestauranteModel> listarCompleto(@PageableDefault(size = 10) Pageable pageable) {
        Page<Restaurante> restaurantesPage = restauranteRepository.findAll(pageable);
        return restaurantesPage.map(restaurante -> restauranteModelAssembler.toModel(restaurante));
    }

    // 6. NOVO MÉTODO PARA TESTAR CONSULTA COMPOSTA (Query Method) - Path Fixo 1
    // GET /restaurantes/por-nome-e-cozinha?nome=Thai&cozinhaId=1
    @GetMapping("/por-nome-e-cozinha")
    public List<RestauranteModel> buscarPorNomeECozinha(
            @RequestParam("nome") String nome,
            @RequestParam("cozinhaId") Long cozinhaId) {

        // Chama o Service que utiliza o Query Method findByNomeContainingAndCozinhaId
        List<Restaurante> restaurantes = cadastroRestaurante.buscar(nome, cozinhaId);

        // Note: Aqui mantemos RestauranteModel pois é uma busca específica.
        return restauranteModelAssembler.toCollectionModel(restaurantes);
    }

    // ** 7. NOVO MÉTODO: BUSCA DINÂMICA CUSTOMIZADA (Criteria API -> AGORA SPECIFICATIONS) ** - Path Fixo 2
    // GET /restaurantes/busca-avancada?nome=Thai&taxaFreteInicial=10&taxaFreteFinal=20&page=0&size=10&dataAbertura=2024-01-01T00:00:00-03:00
    @GetMapping("/busca-avancada")
    public Page<RestauranteResumoModel> buscarDinamico(
            RestauranteFilter filtro, // Recebe os filtros como parâmetros de query
            @PageableDefault(size = 10) Pageable pageable) {

        // 1. Cria a Specification dinâmica usando o DTO de filtro
        Specification<Restaurante> spec = RestauranteSpecs.usandoFiltro(filtro);
        
        // 2. Chama o findAll diretamente no Repositório (JpaSpecificationExecutor), 
        // corrigindo a referência circular ao não chamar o método customizado findRestaurantes()
        Page<Restaurante> restaurantesPage = restauranteRepository.findAll(spec, pageable);

        // 3. Mapeia o Page<Restaurante> para Page<RestauranteResumoModel>
        return restaurantesPage.map(restaurante -> restauranteResumoModelAssembler.toModel(restaurante));
    }
    // ** FIM BUSCA DINÂMICA **

    // ** 8. NOVO MÉTODO: BUSCA POR NAMED QUERY ** - Path Fixo 3
    // GET /restaurantes/por-taxa-frete-exata?taxaFrete=10
    @GetMapping("/por-taxa-frete-exata")
    public List<RestauranteModel> buscarPorTaxaFreteExata(
            @RequestParam BigDecimal taxaFrete) {

        // Chama o Service que utiliza a Named Query
        List<Restaurante> restaurantes = cadastroRestaurante.buscarPorTaxaFreteExata(taxaFrete);

        // Note: Aqui mantemos RestauranteModel pois é uma busca específica.
        return restauranteModelAssembler.toCollectionModel(restaurantes);
    }
    // ** FIM NAMED QUERY **

    // 2. GET /restaurantes/{restauranteId} (Buscar por ID) - **Path VARIÁVEL, AGORA DEPOIS DOS FIXOS**
    @GetMapping("/{restauranteId}")
    public RestauranteModel buscar(@PathVariable Long restauranteId) {
        Restaurante restaurante = cadastroRestaurante.buscarOuFalhar(restauranteId);

        return restauranteModelAssembler.toModel(restaurante);
    }

    // 3. POST /restaurantes (ADICIONAR)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RestauranteModel adicionar(@RequestBody @Valid RestauranteInput restauranteInput) {
        try {
            // 1. Converte o DTO de Entrada para a Entidade
            Restaurante restaurante = restauranteInputDisassembler.toDomainObject(restauranteInput);

            // 2. Salva a Entidade no Service
            restaurante = cadastroRestaurante.salvar(restaurante);

            // 3. Converte a Entidade salva para o DTO de Saída
            return restauranteModelAssembler.toModel(restaurante);
        } catch (CozinhaNaoEncontradaException e) {
            throw new NegocioException(e.getMessage(), e);
        }
    }

    // 4. PUT /restaurantes/{restauranteId} (ATUALIZAR)
    @PutMapping("/{restauranteId}")
    public RestauranteModel atualizar(@PathVariable Long restauranteId,
                                     @RequestBody @Valid RestauranteInput restauranteInput) {
        try {
            // Tenta buscar a entidade existente no banco
            Restaurante restauranteAtual = cadastroRestaurante.buscarOuFalhar(restauranteId);

            // 1. Copia as propriedades do DTO de Entrada para a Entidade existente
            restauranteInputDisassembler.copyToDomainObject(restauranteInput, restauranteAtual);

            // 2. Salva a Entidade atualizada
            Restaurante restauranteSalvo = cadastroRestaurante.salvar(restauranteAtual);

            // 3. Converte a Entidade salva para o DTO de Saída
            return restauranteModelAssembler.toModel(restauranteSalvo);
        } catch (CozinhaNaoEncontradaException e) {
            throw new NegocioException(e.getMessage(), e);
        }
    }

    // 5. PATCH /restaurantes/{restauranteId} (ATUALIZAÇÃO PARCIAL)
    @PatchMapping("/{restauranteId}")
    public RestauranteModel atualizarParcial(@PathVariable Long restauranteId,
                                             @RequestBody Map<String, Object> campos) {
        Restaurante restauranteAtual = cadastroRestaurante.buscarOuFalhar(restauranteId);

        merge(campos, restauranteAtual);

        // 1. Converte a Entidade Restaurante (com o PATCH aplicado) para RestauranteModel (DTO de SAÍDA)
        RestauranteModel restauranteModel = restauranteModelAssembler.toModel(restauranteAtual);

        // 2. Converte o RestauranteModel para RestauranteInput (DTO de ENTRADA)
        RestauranteInput restauranteInput = modelMapper.map(restauranteModel, RestauranteInput.class);

        // 3. Chama o método PUT, delegando a validação e salvamento.
        return atualizar(restauranteId, restauranteInput);
    }

    // Método auxiliar para fazer o merge do Patch
    private void merge(Map<String, Object> dadosOrigem, Restaurante restauranteDestino) {
        ObjectMapper objectMapper = new ObjectMapper();
        // Configura o ObjectMapper para não falhar se campos extras forem encontrados
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, true);

        // 1. Converte o Map de dadosOrigem para um objeto Restaurante.class
        Restaurante restauranteOrigem = objectMapper.convertValue(dadosOrigem, Restaurante.class);

        dadosOrigem.forEach((nomePropriedade, valorPropriedade) -> {
            Field field = ReflectionUtils.findField(Restaurante.class, nomePropriedade);
            // Torna o campo acessível para ser alterado
            field.setAccessible(true);

            // Obtém o valor do campo no objeto Restaurante de origem (que veio do JSON)
            Object novoValor = ReflectionUtils.getField(field, restauranteOrigem);

            // Seta o valor no objeto Restaurante de destino (o que veio do banco)
            ReflectionUtils.setField(field, restauranteDestino, novoValor);
        });
    }

    // 📢 NOVO MÉTODO: Ativar Restaurante (Individual)
    // PUT /restaurantes/{restauranteId}/ativo
    @PutMapping("/{restauranteId}/ativo")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void ativar(@PathVariable Long restauranteId) {
        cadastroRestaurante.ativar(restauranteId);
    }

    // 📢 NOVO MÉTODO: Inativar Restaurante (Individual)
    // PUT /restaurantes/{restauranteId}/inativo
    @PutMapping("/{restauranteId}/inativo")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void inativar(@PathVariable Long restauranteId) {
        cadastroRestaurante.inativar(restauranteId);
    }

    // ⭐ NOVO MÉTODO: Ativar Restaurantes em Lote (Em Massa)
    // PUT /restaurantes/ativacoes
    @PutMapping("/ativacoes")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void ativarEmMassa(@RequestBody List<Long> restauranteIds) {
        cadastroRestaurante.ativar(restauranteIds);
    }

    // ⭐ NOVO MÉTODO: Inativar Restaurantes em Lote (Em Massa)
    // PUT /restaurantes/inativacoes
    @PutMapping("/inativacoes")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void inativarEmMassa(@RequestBody List<Long> restauranteIds) {
        cadastroRestaurante.inativar(restauranteIds);
    }

    // ⭐ NOVO MÉTODO PARA USAR SPECIFICATIONS ** (Frete Grátis)
    // GET /restaurantes/spec-frete-gratis?nome=Thai
    @GetMapping("/spec-frete-gratis")
    public List<RestauranteModel> freteGratis(String nome) {
        // Usa as Specifications que criamos, combinando-as.
        // TaxaFreteGratis está implementada em RestauranteSpecs como taxa <= 0 (BigDecimal.ZERO).
        Specification<Restaurante> comFreteGratis = RestauranteSpecs.comTaxaFreteGratis(BigDecimal.ZERO);
        
        // Specification para buscar por nome (se o nome não for nulo/vazio)
        Specification<Restaurante> comNomeSemelhante = RestauranteSpecs.comNomeSemelhante(nome);

        // Combina as Specifications usando 'and()'
        // O método findAll(Specification) é herdado do JpaSpecificationExecutor
        List<Restaurante> restaurantes = restauranteRepository.findAll(comFreteGratis.and(comNomeSemelhante));
        
        return restauranteModelAssembler.toCollectionModel(restaurantes);
    }
}