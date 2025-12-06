package com.algafood.algafood_api.domain.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.algafood.algafood_api.domain.exception.NegocioException;
import com.algafood.algafood_api.domain.model.OauthRegisteredClient;
import com.algafood.algafood_api.domain.repository.OauthRegisteredClientRepository;

@Service
public class OauthRegisteredClientService {

    private final OauthRegisteredClientRepository oauthRegisteredClientRepository;
    private final PasswordEncoder passwordEncoder;

    public OauthRegisteredClientService(OauthRegisteredClientRepository oauthRegisteredClientRepository,
                                        PasswordEncoder passwordEncoder) {
        this.oauthRegisteredClientRepository = oauthRegisteredClientRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public OauthRegisteredClient salvar(OauthRegisteredClient client) {
        // Valida duplicidade de clientId
        OauthRegisteredClient existente = oauthRegisteredClientRepository.findByClientId(client.getClientId());
        if (existente != null && !existente.getId().equals(client.getId())) {
            throw new NegocioException("Já existe um cliente registrado com o clientId informado.");
        }

        // Encripta o clientSecret antes de salvar
        client.setClientSecret(passwordEncoder.encode(client.getClientSecret()));

        return oauthRegisteredClientRepository.save(client);
    }

    @Transactional
    public void excluir(Long id) {
        if (!oauthRegisteredClientRepository.existsById(id)) {
            throw new NegocioException("Cliente não encontrado para exclusão.");
        }
        oauthRegisteredClientRepository.deleteById(id);
    }
}
