package com.algafood.algafood_api.controller;

import java.util.List;
import jakarta.validation.Valid;

import org.springframework.beans.BeanUtils;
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

import com.algafood.algafood_api.api.assembler.EstadoModelAssembler;
import com.algafood.algafood_api.api.disassembler.EstadoInputDisassembler;
import com.algafood.algafood_api.api.model.EstadoModel;
import com.algafood.algafood_api.api.model.input.EstadoInputModel;
import com.algafood.algafood_api.domain.model.Estado;
import com.algafood.algafood_api.domain.repository.EstadoRepository;
import com.algafood.algafood_api.domain.service.CadastroEstadoService;
// OBS: EntidadeEmUsoException, EntidadeNaoEncontradaException, NegocioException
// não são mais necessários neste Controller pois estão no Service ou Handler.

@RestController
@RequestMapping("/estados")
public class EstadoController {

    @Autowired
    private EstadoRepository estadoRepository;

    @Autowired
    private CadastroEstadoService cadastroEstado;

    // NOVO: Injetar Assembler e Disassembler
    @Autowired
    private EstadoModelAssembler estadoModelAssembler;

    @Autowired
    private EstadoInputDisassembler estadoInputDisassembler;

    // 1. GET /estados (Refatorado para usar DTO de Saída)
    @GetMapping
    public List<EstadoModel> listar() {
        List<Estado> todosEstados = estadoRepository.findAll();
        
        // Mapeia a lista de Entidade para DTO de Saída (EstadoModel)
        return estadoModelAssembler.toCollectionModel(todosEstados);
    }

    // 2. GET /estados/{estadoId} (Refatorado para usar DTO de Saída)
    @GetMapping("/{estadoId}")
    public EstadoModel buscar(@PathVariable Long estadoId) {
        // Confia no Service para buscar ou lançar a exceção (404)
        Estado estado = cadastroEstado.buscarOuFalhar(estadoId);
        
        // Mapeia a Entidade para DTO de Saída
        return estadoModelAssembler.toModel(estado);
    }

    // 3. POST /estados (Refatorado para usar DTO de Entrada/Saída)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EstadoModel adicionar(@RequestBody @Valid EstadoInputModel estadoInput) {
        // Converte o DTO de Entrada para a Entidade
        Estado estado = estadoInputDisassembler.toDomainObject(estadoInput);
        
        // Salva
        estado = cadastroEstado.salvar(estado);
        
        // Retorna o DTO de Saída
        return estadoModelAssembler.toModel(estado);
    }

    // 4. PUT /estados/{estadoId} (Refatorado para usar DTO de Entrada/Saída)
    @PutMapping("/{estadoId}")
    public EstadoModel atualizar(@PathVariable Long estadoId,
                                 @RequestBody @Valid EstadoInputModel estadoInput) {
        // Busca a entidade existente (ou lança 404 se não encontrar)
        Estado estadoAtual = cadastroEstado.buscarOuFalhar(estadoId);

        // Copia as propriedades do DTO de Entrada para a Entidade existente
        estadoInputDisassembler.copyToDomainObject(estadoInput, estadoAtual);
        
        // Salva e retorna o DTO de Saída
        Estado estadoSalvo = cadastroEstado.salvar(estadoAtual);
        return estadoModelAssembler.toModel(estadoSalvo);
    }

    // 5. DELETE /estados/{estadoId} (Já estava limpo, mantido)
    @DeleteMapping("/{estadoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(@PathVariable Long estadoId) {
        // O Service lança a exceção que o ApiExceptionHandler irá mapear (404 ou 409)
        cadastroEstado.excluir(estadoId);
    }
}