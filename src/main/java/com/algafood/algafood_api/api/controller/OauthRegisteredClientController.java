package com.algafood.algafood_api.api.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.algafood.algafood_api.domain.model.OauthRegisteredClient;
import com.algafood.algafood_api.domain.repository.OauthRegisteredClientRepository;
import com.algafood.algafood_api.domain.service.OauthRegisteredClientService;

@RestController
@RequestMapping("/oauth-clients")
public class OauthRegisteredClientController {

    private final OauthRegisteredClientRepository repository;
    private final OauthRegisteredClientService service;

    public OauthRegisteredClientController(OauthRegisteredClientRepository repository,
                                           OauthRegisteredClientService service) {
        this.repository = repository;
        this.service = service;
    }

    @GetMapping
    public List<OauthRegisteredClient> listar() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<OauthRegisteredClient> buscar(@PathVariable Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public OauthRegisteredClient adicionar(@RequestBody OauthRegisteredClient client) {
        return service.salvar(client);
    }

    @PutMapping("/{id}")
    public ResponseEntity<OauthRegisteredClient> atualizar(@PathVariable Long id,
                                                           @RequestBody OauthRegisteredClient client) {
        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        client.setId(id);
        return ResponseEntity.ok(service.salvar(client));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
