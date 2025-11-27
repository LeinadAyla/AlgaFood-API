package com.algafood.algafood_api.api.controller;

import com.algafood.algafood_api.api.openapi.model.ProblemModelOpenApi;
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

import com.algafood.algafood_api.api.model.GrupoModel; // DTO de Saída
import com.algafood.algafood_api.domain.model.Usuario;
import com.algafood.algafood_api.domain.model.Grupo;
import com.algafood.algafood_api.domain.service.CadastroUsuarioService; // Para buscar o Usuário pai

import org.modelmapper.ModelMapper;

// ⭐ Controller de sub-recurso: /usuarios/{id}/grupos
@RestController
@RequestMapping(value = "/usuarios/{usuarioId}/grupos")
public class UsuarioGrupoController {

    @Autowired
    private CadastroUsuarioService cadastroUsuario;

    @Autowired
    private ModelMapper modelMapper;

    // 1. LISTAR GRUPOS ASSOCIADOS
    @GetMapping
    public List<GrupoModel> listar(@PathVariable Long usuarioId) {
        // Busca o usuário pai (lança 404 se não encontrar)
        Usuario usuario = cadastroUsuario.buscarOuFalhar(usuarioId);
        
        // Mapeia a coleção de Entidades (Grupo) para a coleção de DTOs (GrupoModel)
        return toCollectionModel(usuario.getGrupos().stream().toList());
    }

    // 2. ASSOCIAR GRUPO
    @PutMapping("/{grupoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void associar(@PathVariable Long usuarioId, @PathVariable Long grupoId) {
        cadastroUsuario.associarGrupo(usuarioId, grupoId);
    }

    // 3. DESASSOCIAR GRUPO
    @DeleteMapping("/{grupoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desassociar(@PathVariable Long usuarioId, @PathVariable Long grupoId) {
        cadastroUsuario.desassociarGrupo(usuarioId, grupoId);
    }

    // --- MÉTODOS DE CONVERSÃO MODELMAPPER ---
    
    private GrupoModel toModel(Grupo grupo) {
        return modelMapper.map(grupo, GrupoModel.class);
    }
    
    private List<GrupoModel> toCollectionModel(List<Grupo> grupos) {
        return grupos.stream()
                .map(this::toModel)
                .collect(Collectors.toList());
    }
}