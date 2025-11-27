package com.algafood.algafood_api.domain.service;

import java.util.Optional; // ⭐ Importação necessária

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.algafood.algafood_api.domain.exception.EntidadeEmUsoException;
import com.algafood.algafood_api.domain.exception.NegocioException;
import com.algafood.algafood_api.domain.exception.UsuarioNaoEncontradoException;
import com.algafood.algafood_api.domain.model.Grupo;
import com.algafood.algafood_api.domain.model.Usuario;
import com.algafood.algafood_api.domain.repository.UsuarioRepository;

@Service
public class CadastroUsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private CadastroGrupoService cadastroGrupo;

    @Autowired(required = false)
    private PasswordEncoder passwordEncoder;

    private static final String MSG_USUARIO_EM_USO =
            "Usuário de código %d não pode ser removido, pois está em uso.";


    // 1. MÉTODO DE SALVAMENTO: Adicionando verificação de E-mail Duplicado (12.11)
    @Transactional
    public Usuario salvar(Usuario usuario) {

        // ⭐ 1. Desanexa a instância do JPA/Hibernate para garantir que a busca por e-mail funcione corretamente
        // Se a instância atual for a mesma salva no repositório, ela será ignorada na busca.
        usuarioRepository.detach(usuario);

        // ⭐ 2. Busca por e-mail e verifica duplicidade (Regra 12.11)
        Optional<Usuario> usuarioExistente = usuarioRepository.findByEmail(usuario.getEmail());

        if (usuarioExistente.isPresent() && !usuarioExistente.get().equals(usuario)) {
            // Se encontrou um usuário existente com o mesmo e-mail,
            // E esse usuário existente tem um ID diferente do usuário que estamos tentando salvar/atualizar
            throw new NegocioException(
                String.format("Já existe um usuário cadastrado com o e-mail %s", usuario.getEmail()));
        }

        // 3. Lógica de criptografia de senha (se o usuário for novo OU se a senha foi alterada)
        if (usuario.isNovo() || usuario.getSenha() != null) { 
            // Criptografa a senha antes de salvar
            usuario.setSenha(passwordEncoder.encode(usuario.getSenha()));
        }

        return usuarioRepository.save(usuario);
    }

    // 2. MÉTODO DE ALTERAÇÃO DE SENHA (A LÓGICA PRINCIPAL)
    @Transactional
    public void alterarSenha(Long usuarioId, String senhaAtual, String novaSenha) {
        // 1. Busca o usuário (lança 404 se não encontrar)
        Usuario usuario = buscarOuFalhar(usuarioId);

        // 2. Valida se a senha atual confere
        if (passwordEncoder != null && !passwordEncoder.matches(senhaAtual, usuario.getSenha())) {
            // Se as senhas não combinam, lança exceção (HTTP 400 Bad Request)
            throw new NegocioException("Senha atual informada não coincide com a senha do usuário.");
        }

        // 3. Define a nova senha (ela será criptografada no método salvar)
        usuario.setSenha(novaSenha);

        // 4. Salva (o método salvar fará a criptografia)
        usuarioRepository.save(usuario);
    }

    // ⭐ MÉTODO PARA ASSOCIAR GRUPO
    @Transactional
    public void associarGrupo(Long usuarioId, Long grupoId) {
        Usuario usuario = buscarOuFalhar(usuarioId);
        // Assumindo que você tem um método buscarOuFalhar no CadastroGrupoService
        Grupo grupo = cadastroGrupo.buscarOuFalhar(grupoId);

        usuario.adicionarGrupo(grupo); 
    }

    // ⭐ MÉTODO PARA DESASSOCIAR GRUPO
    @Transactional
    public void desassociarGrupo(Long usuarioId, Long grupoId) {
        Usuario usuario = buscarOuFalhar(usuarioId);
        Grupo grupo = cadastroGrupo.buscarOuFalhar(grupoId);

        usuario.removerGrupo(grupo); 
    }


    // Método de exclusão base
    @Transactional
    public void excluir(Long usuarioId) {
        try {
            usuarioRepository.deleteById(usuarioId);
            usuarioRepository.flush();

        } catch (EmptyResultDataAccessException e) {
            throw new UsuarioNaoEncontradoException(usuarioId);

        } catch (DataIntegrityViolationException e) {
            throw new EntidadeEmUsoException(
                String.format(MSG_USUARIO_EM_USO, usuarioId));
        }
    }

    // MÉTODO BUSCAR OU FALHAR
    public Usuario buscarOuFalhar(Long usuarioId) {
        return usuarioRepository.findById(usuarioId)
            .orElseThrow(() -> new UsuarioNaoEncontradoException(usuarioId));
    }
}