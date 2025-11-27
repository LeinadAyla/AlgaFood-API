package com.algafood.algafood_api.controller;

import java.util.List;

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

import com.algafood.algafood_api.api.disassembler.GrupoInputDisassembler; // IMPORT CORRIGIDO
import com.algafood.algafood_api.api.assembler.GrupoModelAssembler;
import com.algafood.algafood_api.api.model.GrupoModel;
import com.algafood.algafood_api.api.model.input.GrupoInput;
import com.algafood.algafood_api.domain.model.Grupo;
import com.algafood.algafood_api.domain.repository.GrupoRepository;
import com.algafood.algafood_api.domain.service.CadastroGrupoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping(value = "/grupos")
public class GrupoController {

    @Autowired
    private GrupoRepository grupoRepository;

    @Autowired
    private CadastroGrupoService cadastroGrupo;

    @Autowired
    private GrupoModelAssembler grupoModelAssembler;

    @Autowired
    private GrupoInputDisassembler grupoInputDisassembler; // INJEÇÃO CORRIGIDA

    // 1. GET /grupos (Listar)
    @GetMapping
    public List<GrupoModel> listar() {
        List<Grupo> todosGrupos = grupoRepository.findAll();
        return grupoModelAssembler.toCollectionModel(todosGrupos);
    }

    // 2. GET /grupos/{grupoId} (Buscar por ID)
    @GetMapping("/{grupoId}")
    public GrupoModel buscar(@PathVariable Long grupoId) {
        Grupo grupo = cadastroGrupo.buscarOuFalhar(grupoId);
        return grupoModelAssembler.toModel(grupo);
    }

    // 3. POST /grupos (Criar)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GrupoModel adicionar(@RequestBody @Valid GrupoInput grupoInput) {
        // Converte o DTO de Entrada para a Entidade
        Grupo grupo = grupoInputDisassembler.toDomainObject(grupoInput);

        // Salva a Entidade
        grupo = cadastroGrupo.salvar(grupo);

        // Converte a Entidade salva para o DTO de Saída
        return grupoModelAssembler.toModel(grupo);
    }

    // 4. PUT /grupos/{grupoId} (Atualizar)
    @PutMapping("/{grupoId}")
    public GrupoModel atualizar(@PathVariable Long grupoId,
                                @RequestBody @Valid GrupoInput grupoInput) {
        // Tenta buscar a entidade existente (lança 404 se não encontrar)
        Grupo grupoAtual = cadastroGrupo.buscarOuFalhar(grupoId);

        // Copia as propriedades do DTO de Entrada para a Entidade existente
        grupoInputDisassembler.copyToDomainObject(grupoInput, grupoAtual);

        // Salva a Entidade atualizada
        grupoAtual = cadastroGrupo.salvar(grupoAtual);

        // Converte para o DTO de Saída
        return grupoModelAssembler.toModel(grupoAtual);
    }

    // 5. DELETE /grupos/{grupoId} (Excluir)
    @DeleteMapping("/{grupoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long grupoId) {
        // O Service trata o 404 (Não encontrado) e o 409 (Em uso)
        cadastroGrupo.excluir(grupoId);
    }
}