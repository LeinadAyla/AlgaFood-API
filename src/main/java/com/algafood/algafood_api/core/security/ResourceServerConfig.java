package com.algafood.algafood_api.core.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class ResourceServerConfig {

    @Bean
    @Order(2) // vem depois do Authorization Server
    public SecurityFilterChain resourceServerSecurityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                // Endpoints da API que exigem autenticação
                .requestMatchers("/cozinhas/**", "/restaurantes/**", "/pedidos/**").authenticated()
                // Outros endpoints podem ser públicos
                .anyRequest().permitAll()
            )
            // Configura o Resource Server para validar JWT emitido pelo Authorization Server
            .oauth2ResourceServer(oauth2 -> oauth2.jwt());

        return http.build();
    }
}
