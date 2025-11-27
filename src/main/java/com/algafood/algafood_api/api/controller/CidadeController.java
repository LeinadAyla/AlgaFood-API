package com.algafood.algafood_api.api.controller;

import com.algafood.algafood_api.api.openapi.model.ProblemModelOpenApi;
import java.util.List;

import jakarta.validation.Valid;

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

import com.algafood.algafood_api.api.assembler.CidadeModelAssembler;
import com.algafood.algafood_api.api.disassembler.CidadeInputDisassembler;
import com.algafood.algafood_api.api.model.CidadeModel;
import com.algafood.algafood_api.api.model.input.CidadeInput;
import com.algafood.algafood_api.domain.exception.EstadoNaoEncontradoException;
import com.algafood.algafood_api.domain.exception.NegocioException;
import com.algafood.algafood_api.domain.model.Cidade;
import com.algafood.algafood_api.domain.repository.CidadeRepository;
import com.algafood.algafood_api.domain.service.CadastroCidadeService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;

@RestController
@RequestMapping(value = "/cidades")
public class CidadeController {

    @Autowired
    private CidadeRepository cidadeRepository;

    @Autowired
    private CadastroCidadeService cadastroCidade;

    @Autowired
    private CidadeModelAssembler cidadeModelAssembler;

    @Autowired
    private CidadeInputDisassembler cidadeInputDisassembler;

    @Operation(summary = "Lista todas as cidades")
    @ApiResponse(responseCode = "200", description = "Lista de cidades retornada com sucesso")
    @GetMapping
    public List<CidadeModel> listar() {
        List<Cidade> todasCidades = cidadeRepository.findAll();
        return cidadeModelAssembler.toCollectionModel(todasCidades);
    }

    @Operation(summary = "Busca uma cidade por ID")
    @ApiResponse(responseCode = "200", description = "Cidade encontrada")
    @ApiResponse(responseCode = "404", description = "Cidade não encontrada",
        content = @Content(mediaType = "application/json",
            schema = @Schema(implementation = ProblemModelOpenApi.class)))
    @GetMapping("/{cidadeId}")
    public CidadeModel buscar(@PathVariable Long cidadeId) {
        Cidade cidade = cadastroCidade.buscarOuFalhar(cidadeId);
        return cidadeModelAssembler.toModel(cidade);
    }

    @Operation(summary = "Cadastra uma nova cidade")
    @ApiResponse(responseCode = "201", description = "Cidade cadastrada com sucesso")
    @ApiResponse(responseCode = "400", description = "Dados inválidos",
        content = @Content(mediaType = "application/json",
            schema = @Schema(implementation = ProblemModelOpenApi.class)))
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CidadeModel adicionar(@RequestBody @Valid CidadeInput cidadeInput) {
        try {
            Cidade cidade = cidadeInputDisassembler.toDomainObject(cidadeInput);
            cidade = cadastroCidade.salvar(cidade);
            return cidadeModelAssembler.toModel(cidade);
        } catch (EstadoNaoEncontradoException e) {
            throw new NegocioException(e.getMessage(), e);
        }
    }

    @Operation(summary = "Atualiza uma cidade por ID")
    @ApiResponse(responseCode = "200", description = "Cidade atualizada com sucesso")
    @ApiResponse(responseCode = "400", description = "Dados inválidos",
        content = @Content(mediaType = "application/json",
            schema = @Schema(implementation = ProblemModelOpenApi.class)))
    @ApiResponse(responseCode = "404", description = "Cidade não encontrada",
        content = @Content(mediaType = "application/json",
            schema = @Schema(implementation = ProblemModelOpenApi.class)))
    @PutMapping("/{cidadeId}")
    public CidadeModel atualizar(@PathVariable Long cidadeId,
            @RequestBody @Valid CidadeInput cidadeInput) {
        try {
            Cidade cidadeAtual = cadastroCidade.buscarOuFalhar(cidadeId);
            cidadeInputDisassembler.copyToDomainObject(cidadeInput, cidadeAtual);
            cidadeAtual = cadastroCidade.salvar(cidadeAtual);
            return cidadeModelAssembler.toModel(cidadeAtual);
        } catch (EstadoNaoEncontradoException e) {
            throw new NegocioException(e.getMessage(), e);
        }
    }

    @Operation(summary = "Remove uma cidade por ID")
    @ApiResponse(responseCode = "204", description = "Cidade removida com sucesso")
    @ApiResponse(responseCode = "404", description = "Cidade não encontrada",
        content = @Content(mediaType = "application/json",
            schema = @Schema(implementation = ProblemModelOpenApi.class)))
    @DeleteMapping("/{cidadeId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(@PathVariable Long cidadeId) {
        cadastroCidade.excluir(cidadeId);
    }
}
