package com.algafood.algafood_api.domain.service;

import com.algafood.algafood_api.domain.exception.NegocioException;
import com.algafood.algafood_api.domain.exception.UsuarioNaoEncontradoException;
import com.algafood.algafood_api.domain.model.Usuario;
import com.algafood.algafood_api.domain.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CadastroUsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private CadastroUsuarioService cadastroUsuarioService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void deveSalvarUsuarioComSucesso() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNome("João");
        usuario.setEmail("joao@email.com");
        usuario.setSenha("123");

        when(usuarioRepository.findByEmail(usuario.getEmail())).thenReturn(Optional.empty());
        when(passwordEncoder.encode("123")).thenReturn("encoded123");
        when(usuarioRepository.save(usuario)).thenReturn(usuario);

        Usuario salvo = cadastroUsuarioService.salvar(usuario);

        assertNotNull(salvo);
        assertEquals("João", salvo.getNome());
        assertEquals("encoded123", salvo.getSenha());
        verify(usuarioRepository, times(1)).save(usuario);
    }

    @Test
    void deveLancarExcecaoQuandoEmailDuplicado() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setEmail("joao@email.com");

        Usuario outroUsuario = new Usuario();
        outroUsuario.setId(2L);
        outroUsuario.setEmail("joao@email.com");

        when(usuarioRepository.findByEmail(usuario.getEmail())).thenReturn(Optional.of(outroUsuario));

        assertThrows(NegocioException.class, () -> cadastroUsuarioService.salvar(usuario));
    }

    @Test
    void deveLancarExcecaoQuandoUsuarioNaoEncontrado() {
        Long usuarioId = 99L;
        when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.empty());

        assertThrows(UsuarioNaoEncontradoException.class,
                () -> cadastroUsuarioService.buscarOuFalhar(usuarioId));
    }

    @Test
    void deveLancarExcecaoQuandoSenhaAtualIncorreta() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setSenha("encoded123");

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches("senhaErrada", "encoded123")).thenReturn(false);

        assertThrows(NegocioException.class,
                () -> cadastroUsuarioService.alterarSenha(1L, "senhaErrada", "novaSenha"));
    }
}
