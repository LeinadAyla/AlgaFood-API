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

import com.algafood.algafood_api.api.model.UsuarioModel; // Importa o DTO de Usuário
import com.algafood.algafood_api.domain.model.Restaurante;
import com.algafood.algafood_api.domain.model.Usuario;
import com.algafood.algafood_api.domain.service.CadastroRestauranteService;
import org.modelmapper.ModelMapper;

// Mapeia para o sub-recurso /restaurantes/{id}/responsaveis
@RestController
@RequestMapping("/restaurantes/{restauranteId}/responsaveis")
public class RestauranteUsuarioResponsavelController {

    @Autowired
    private CadastroRestauranteService cadastroRestaurante;

    @Autowired
    private ModelMapper modelMapper;

    // ⭐ MÉTODO LISTAR: Retorna a coleção de Usuários Responsáveis (Item 12.17)
    @GetMapping
    public List<UsuarioModel> listar(@PathVariable Long restauranteId) {
        Restaurante restaurante = cadastroRestaurante.buscarOuFalhar(restauranteId);
        
        // Mapeia a coleção de Entidades (Usuario) para a coleção de DTOs (UsuarioModel)
        return toCollectionModel(restaurante.getResponsaveis().stream().toList());
    }

    // ⭐ MÉTODO ASSOCIAR: Reutiliza o Service (Item 12.17)
    @PutMapping("/{usuarioId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void associar(@PathVariable Long restauranteId, @PathVariable Long usuarioId) {
        cadastroRestaurante.associarResponsavel(restauranteId, usuarioId);
    }

    // ⭐ MÉTODO DESASSOCIAR: Reutiliza o Service (Item 12.17)
    @DeleteMapping("/{usuarioId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desassociar(@PathVariable Long restauranteId, @PathVariable Long usuarioId) {
        cadastroRestaurante.desassociarResponsavel(restauranteId, usuarioId);
    }

    // --- MÉTODOS DE CONVERSÃO MODELMAPPER ---
    
    private UsuarioModel toModel(Usuario usuario) {
        return modelMapper.map(usuario, UsuarioModel.class);
    }
    
    private List<UsuarioModel> toCollectionModel(List<Usuario> usuarios) {
        return usuarios.stream()
                .map(this::toModel)
                .collect(Collectors.toList());
    }
}