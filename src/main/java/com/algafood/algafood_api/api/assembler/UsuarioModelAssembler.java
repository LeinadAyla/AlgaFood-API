package com.algafood.algafood_api.api.assembler;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.algafood.algafood_api.api.model.UsuarioModel;
import com.algafood.algafood_api.domain.model.Usuario;

@Component
public class UsuarioModelAssembler {

    // Injetamos o ModelMapper para facilitar as conversões
    @Autowired
    private ModelMapper modelMapper;

    // 1. Converte uma única Entidade (Usuario) para o DTO (UsuarioModel)
    public UsuarioModel toModel(Usuario usuario) {
        // O ModelMapper cuida da cópia das propriedades de mesmo nome (id, nome, email, dataCadastro)
        return modelMapper.map(usuario, UsuarioModel.class);
    }

    // 2. Converte uma coleção de Entidades (Set, List) para uma Lista de DTOs
    public List<UsuarioModel> toCollectionModel(Collection<Usuario> usuarios) {
        // Utiliza o Stream API para mapear cada usuário na coleção
        return usuarios.stream()
                .map(this::toModel) // Chama o método toModel para cada item
                .collect(Collectors.toList());
    }

}