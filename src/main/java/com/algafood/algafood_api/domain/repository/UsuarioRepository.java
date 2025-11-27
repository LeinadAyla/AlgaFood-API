package com.algafood.algafood_api.domain.repository;

import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.algafood.algafood_api.domain.model.Usuario;

@Repository
public interface UsuarioRepository extends CustomJpaRepository<Usuario, Long> {

    // Método para buscar um usuário pelo seu e-mail (útil para login/validação)
    Optional<Usuario> findByEmail(String email);

}