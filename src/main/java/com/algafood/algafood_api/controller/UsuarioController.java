package com.algafood.algafood_api.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.algafood.algafood_api.api.assembler.UsuarioModelAssembler;
import com.algafood.algafood_api.api.disassembler.UsuarioInputDisassembler; // IMPORT CORRIGIDO
import com.algafood.algafood_api.api.model.UsuarioModel;
import com.algafood.algafood_api.api.model.input.SenhaInput; // DTO para atualização de senha
import com.algafood.algafood_api.api.model.input.UsuarioComSenhaInput; // DTO para POST
import com.algafood.algafood_api.api.model.input.UsuarioInput; // DTO para PUT
import com.algafood.algafood_api.domain.model.Usuario;
import com.algafood.algafood_api.domain.repository.UsuarioRepository;
import com.algafood.algafood_api.domain.service.CadastroUsuarioService;

import jakarta.validation.Valid;

@RestController
@RequestMapping(value = "/usuarios")
public class UsuarioController {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private CadastroUsuarioService cadastroUsuario;

    @Autowired
    private UsuarioModelAssembler usuarioModelAssembler;

    @Autowired
    private UsuarioInputDisassembler usuarioInputDisassembler; // INJEÇÃO CORRIGIDA

    // 1. GET /usuarios (Listar)
    @GetMapping
    public List<UsuarioModel> listar() {
        List<Usuario> todosUsuarios = usuarioRepository.findAll();
        return usuarioModelAssembler.toCollectionModel(todosUsuarios);
    }

    // 2. GET /usuarios/{usuarioId} (Buscar por ID)
    @GetMapping("/{usuarioId}")
    public UsuarioModel buscar(@PathVariable Long usuarioId) {
        Usuario usuario = cadastroUsuario.buscarOuFalhar(usuarioId);
        return usuarioModelAssembler.toModel(usuario);
    }

    // 3. POST /usuarios (Criar)
    // Usamos um DTO específico (UsuarioComSenhaInput) para garantir que a senha seja enviada
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioModel adicionar(@RequestBody @Valid UsuarioComSenhaInput usuarioComSenhaInput) {
        // Converte o DTO de Entrada para a Entidade
        Usuario usuario = usuarioInputDisassembler.toDomainObject(usuarioComSenhaInput);

        // Salva a Entidade
        usuario = cadastroUsuario.salvar(usuario);

        // Converte a Entidade salva para o DTO de Saída
        return usuarioModelAssembler.toModel(usuario);
    }

    // 4. PUT /usuarios/{usuarioId} (Atualizar)
    // Usamos UsuarioInput (sem a anotação @NotBlank na senha),
    // pois a senha não deve ser obrigatória na atualização de dados comuns.
    @PutMapping("/{usuarioId}")
    public UsuarioModel atualizar(@PathVariable Long usuarioId,
                                  @RequestBody @Valid UsuarioInput usuarioInput) {
        // Tenta buscar a entidade existente
        Usuario usuarioAtual = cadastroUsuario.buscarOuFalhar(usuarioId);

        // O mapeamento copia os campos (nome, email) para a entidade existente,
        // mas ignora a senha se o UsuarioInput não a tiver enviado.
        usuarioInputDisassembler.copyToDomainObject(usuarioInput, usuarioAtual);

        // A senha deve ser nula aqui, garantindo que ela não seja sobrescrita como nula
        // pelo ModelMapper (o ModelMapper ignora valores nulos por padrão se não configurado o contrário).

        // Salva a Entidade atualizada
        usuarioAtual = cadastroUsuario.salvar(usuarioAtual);

        // Converte para o DTO de Saída
        return usuarioModelAssembler.toModel(usuarioAtual);
    }

    // 5. PUT /usuarios/{usuarioId}/senha (Atualizar Senha)
    /**
     * Endpoint dedicado para atualização da senha, garantindo que o usuário só envie a senha e a confirmação.
     * @param usuarioId O ID do usuário.
     * @param senhaInput O DTO contendo a senha atual e a nova senha.
     */
    @PutMapping("/{usuarioId}/senha")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void alterarSenha(@PathVariable Long usuarioId, @RequestBody @Valid SenhaInput senhaInput) {
        // O service será responsável por:
        // 1. Buscar o usuário.
        // 2. Verificar se a senha atual confere com a senha antiga.
        // 3. Verificar se a nova senha e a confirmação são iguais.
        // 4. Salvar a nova senha criptografada.
        cadastroUsuario.alterarSenha(usuarioId, senhaInput.getSenhaAtual(), senhaInput.getNovaSenha());
    }

    // Opcional: DELETE /usuarios/{usuarioId} (Excluir)
    /*
    @DeleteMapping("/{usuarioId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long usuarioId) {
        cadastroUsuario.excluir(usuarioId);
    }
    */
}