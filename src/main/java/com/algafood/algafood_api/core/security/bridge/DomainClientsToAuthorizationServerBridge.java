package com.algafood.algafood_api.core.security.bridge;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.server.authorization.client.InMemoryRegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.stereotype.Component;

import com.algafood.algafood_api.domain.model.OauthRegisteredClient;
import com.algafood.algafood_api.domain.repository.OauthRegisteredClientRepository;

@Component
public class DomainClientsToAuthorizationServerBridge {

    private final OauthRegisteredClientRepository domainRepository;

    public DomainClientsToAuthorizationServerBridge(OauthRegisteredClientRepository domainRepository) {
        this.domainRepository = domainRepository;
    }

    public org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository asRegisteredClientRepository() {
        List<RegisteredClient> clients =
                domainRepository.findAll().stream()
                        .map(domain -> {
                            // Garante que sempre exista um ID válido
                            String id = (domain.getId() != null) 
                                    ? domain.getId().toString() 
                                    : UUID.randomUUID().toString();

                            RegisteredClient.Builder builder = RegisteredClient
                                    .withId(id)
                                    .clientId(domain.getClientId())
                                    .clientSecret(domain.getClientSecret())
                                    .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC);

                            // Grant types dinâmicos
                            if (domain.getGrantTypes() != null && !domain.getGrantTypes().isBlank()) {
                                for (String grant : domain.getGrantTypes().split(",")) {
                                    builder.authorizationGrantType(new AuthorizationGrantType(grant.trim()));
                                }
                            } else {
                                // fallback padrão
                                builder.authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                                       .authorizationGrantType(AuthorizationGrantType.REFRESH_TOKEN);
                            }

                            // Redirect URI
                            if (domain.getRedirectUri() != null && !domain.getRedirectUri().isBlank()) {
                                builder.redirectUri(domain.getRedirectUri());
                            }

                            // Scopes
                            if (domain.getScopes() != null && !domain.getScopes().isBlank()) {
                                for (String scope : domain.getScopes().split(",")) {
                                    builder.scope(scope.trim());
                                }
                            } else {
                                builder.scope("read");
                            }

                            return builder.build();
                        })
                        .collect(Collectors.toList());

        return new InMemoryRegisteredClientRepository(clients);
    }
}
