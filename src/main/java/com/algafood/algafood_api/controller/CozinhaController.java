package com.algafood.algafood_api.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.server.ResponseStatusException;

import jakarta.validation.Valid;

// Imports de Swagger/OpenAPI
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

// Imports de Classes de Negócio/DTO
import com.algafood.algafood_api.api.Problem;
import com.algafood.algafood_api.api.assembler.CozinhaModelAssembler;
import com.algafood.algafood_api.api.disassembler.CozinhaInputDisassembler;
import com.algafood.algafood_api.api.model.CozinhaModel;
import com.algafood.algafood_api.api.model.input.CozinhaInput;
import com.algafood.algafood_api.domain.model.Cozinha;
import com.algafood.algafood_api.domain.repository.CozinhaRepository;
import com.algafood.algafood_api.domain.service.CadastroCozinhaService;

@Tag(name = "Cozinhas", description = "Gerencia o cadastro de cozinhas")
@RestController
@RequestMapping(value = "/cozinhas", produces = MediaType.APPLICATION_JSON_VALUE)
public class CozinhaController {

    @Autowired
    private CozinhaRepository cozinhaRepository;

    @Autowired
    private CadastroCozinhaService cadastroCozinha;

    @Autowired
    private CozinhaModelAssembler cozinhaModelAssembler;

    @Autowired
    private CozinhaInputDisassembler cozinhaInputDisassembler;

    // ========================= 1. GET /cozinhas (Listar) =========================
    @Operation(summary = "Lista todas as cozinhas")
    @ApiResponse(responseCode = "200", description = "Lista retornada com sucesso")
    @GetMapping
    public List<CozinhaModel> listar() {
        List<Cozinha> todasCozinhas = cozinhaRepository.findAll();

        return cozinhaModelAssembler.toCollectionModel(todasCozinhas);
    }

    // ========================= 2. GET /cozinhas/{cozinhaId} (Buscar por ID) =========================
    @Operation(summary = "Busca uma cozinha por ID")
    @ApiResponse(responseCode = "200", description = "Cozinha encontrada")
    @ApiResponse(responseCode = "404", description = "Cozinha não encontrada",
        content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                           schema = @Schema(implementation = Problem.class)))
    @GetMapping("/{cozinhaId}")
    public ResponseEntity<CozinhaModel> buscar(
            @Parameter(description = "ID da cozinha", example = "1") @PathVariable Long cozinhaId) {
        
        Cozinha cozinha = cadastroCozinha.buscarOuFalhar(cozinhaId);
        
        return ResponseEntity.ok(cozinhaModelAssembler.toModel(cozinha));
        
        // OBS: Eu simplifiquei o método 'buscar' para usar o 'buscarOuFalhar' do serviço,
        // que lança EntidadeNaoEncontradaException, garantindo que o ApiExceptionHandler
        // retorne o 404 padronizado, sem a necessidade do bloco if/else.
    }
    
    // ========================= 6. NOVO MÉTODO PARA TESTAR QUERY METHOD (Buscar por nome contendo) =========================
    @Operation(summary = "Busca cozinhas por nome contendo um termo")
    @ApiResponse(responseCode = "200", description = "Lista de cozinhas filtrada")
    @GetMapping("/por-nome")
    public List<CozinhaModel> buscarPorNome(@RequestParam String nome) {
        List<Cozinha> cozinhasEncontradas =
            cozinhaRepository.findTodasByNomeContainingIgnoreCase(nome);

        return cozinhaModelAssembler.toCollectionModel(cozinhasEncontradas);
    }
    
    // ========================= 3. POST /cozinhas (ADICIONAR) =========================
    @Operation(summary = "Cadastra uma nova cozinha")
    @ApiResponse(responseCode = "201", description = "Cozinha cadastrada com sucesso")
    @ApiResponse(responseCode = "400", description = "Dados de cozinha inválidos",
        content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                           schema = @Schema(implementation = Problem.class)))
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CozinhaModel adicionar(@RequestBody @Valid CozinhaInput cozinhaInput) {
        Cozinha cozinha = cozinhaInputDisassembler.toDomainObject(cozinhaInput);

        cozinha = cadastroCozinha.salvar(cozinha);

        return cozinhaModelAssembler.toModel(cozinha);
    }

    // ========================= 4. PUT /cozinhas/{cozinhaId} (ATUALIZAR) =========================
    @Operation(summary = "Atualiza uma cozinha por ID")
    @ApiResponse(responseCode = "200", description = "Cozinha atualizada com sucesso")
    @ApiResponse(responseCode = "400", description = "Dados inválidos",
        content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                           schema = @Schema(implementation = Problem.class)))
    @ApiResponse(responseCode = "404", description = "Cozinha não encontrada",
        content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                           schema = @Schema(implementation = Problem.class)))
    @PutMapping("/{cozinhaId}")
    public CozinhaModel atualizar(
            @Parameter(description = "ID da cozinha", example = "1") @PathVariable Long cozinhaId,
            @RequestBody @Valid CozinhaInput cozinhaInput) {

        Cozinha cozinhaAtual = cadastroCozinha.buscarOuFalhar(cozinhaId);
        
        cozinhaInputDisassembler.copyToDomainObject(cozinhaInput, cozinhaAtual);

        Cozinha cozinhaSalva = cadastroCozinha.salvar(cozinhaAtual);

        return cozinhaModelAssembler.toModel(cozinhaSalva);
    }

    // ========================= 5. DELETE /cozinhas/{cozinhaId} (Remover) =========================
    @Operation(summary = "Exclui uma cozinha por ID")
    @ApiResponse(responseCode = "204", description = "Cozinha excluída com sucesso")
    @ApiResponse(responseCode = "404", description = "Cozinha não encontrada",
        content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                           schema = @Schema(implementation = Problem.class)))
    @ApiResponse(responseCode = "409", description = "Cozinha em uso (Violação de FK)",
        content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                           schema = @Schema(implementation = Problem.class)))
    @DeleteMapping("/{cozinhaId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(
            @Parameter(description = "ID da cozinha", example = "1") @PathVariable Long cozinhaId) {
        
        cadastroCozinha.excluir(cozinhaId);
    }
    
    // ========================= MÉTODO TEMPORÁRIO PARA TESTAR ERRO 500 =========================
    @Operation(summary = "Força um erro interno (Status 500) para testar o tratamento de exceções")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor",
        content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                           schema = @Schema(implementation = Problem.class)))
    @GetMapping("/erro-500")
    public void forcarErro() {
        throw new RuntimeException("Ocorreu um erro forçado no servidor para testes.");
    }
}