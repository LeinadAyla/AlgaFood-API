package com.algafood.algafood_api.controller;
 // ⭐ PACOTE CORRIGIDO

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.algafood.algafood_api.api.model.PermissaoModel; // DTO de Saída
import com.algafood.algafood_api.domain.model.Grupo;
import com.algafood.algafood_api.domain.model.Permissao;
import com.algafood.algafood_api.domain.service.CadastroGrupoService;

import org.modelmapper.ModelMapper; // ⭐ NOVO IMPORT: Usando ModelMapper

@RestController
// Mapeamento base para o sub-recurso
@RequestMapping(value = "/grupos/{grupoId}/permissoes")
public class GrupoPermissaoController {

    @Autowired
    private CadastroGrupoService cadastroGrupo;

    @Autowired
    private ModelMapper modelMapper; // ⭐ USANDO MODELMAPPER

    // 1. GET /grupos/{grupoId}/permissoes (Listar)
    /**
     * Lista todas as permissões associadas a um grupo específico.
     * @param grupoId O ID do grupo.
     * @return Uma lista de DTOs de Permissão.
     */
    @GetMapping
    public List<PermissaoModel> listar(@PathVariable Long grupoId) {
        // 1. Busca o Grupo (lança 404 se não encontrar)
        Grupo grupo = cadastroGrupo.buscarOuFalhar(grupoId);

        // 2. Converte a coleção de Permissões para DTO
        return toCollectionModel(grupo.getPermissoes().stream().toList()); // ⭐ USANDO CONVERSÃO COM MAPPER
    }

    // 2. PUT /grupos/{grupoId}/permissoes/{permissaoId} (Associar)
    /**
     * Associa uma permissão a um grupo.
     * @param grupoId O ID do grupo.
     * @param permissaoId O ID da permissão a ser associada.
     */
    @PutMapping("/{permissaoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void associar(@PathVariable Long grupoId, @PathVariable Long permissaoId) {
        cadastroGrupo.associarPermissao(grupoId, permissaoId);
    }

    // 3. DELETE /grupos/{grupoId}/permissoes/{permissaoId} (Desassociar)
    /**
     * Desassocia uma permissão de um grupo.
     * @param grupoId O ID do grupo.
     * @param permissaoId O ID da permissão a ser desassociada.
     */
    @DeleteMapping("/{permissaoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desassociar(@PathVariable Long grupoId, @PathVariable Long permissaoId) {
        cadastroGrupo.desassociarPermissao(grupoId, permissaoId);
    }
    
    // --- MÉTODOS DE CONVERSÃO MODELMAPPER ---
    
    private PermissaoModel toModel(Permissao permissao) {
        return modelMapper.map(permissao, PermissaoModel.class);
    }
    
    private List<PermissaoModel> toCollectionModel(List<Permissao> permissoes) {
        return permissoes.stream()
                .map(this::toModel)
                .collect(Collectors.toList());
    }
}