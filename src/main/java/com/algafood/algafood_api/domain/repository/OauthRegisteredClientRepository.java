package com.algafood.algafood_api.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.algafood.algafood_api.domain.model.OauthRegisteredClient;

public interface OauthRegisteredClientRepository extends JpaRepository<OauthRegisteredClient, Long> {

    OauthRegisteredClient findByClientId(String clientId);
}
