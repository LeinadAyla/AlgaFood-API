package com.algafood.algafood_api.core.security;

import org.springframework.boot.autoconfigure.security.servlet.PathRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

import static org.springframework.security.config.Customizer.withDefaults;

import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

@Configuration
@EnableMethodSecurity(prePostEnabled = true)
public class WebSecurityConfig {

    @Value("${algafood.security.jwt.secret:changeit12345678901234567890}")
    private String jwtSecret; // apenas para desenvolvimento

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                // liberar swagger / openapi / webjars
                .requestMatchers("/v3/api-docs/**", "/swagger-ui.html", "/swagger-ui/**", "/swagger-resources/**", "/webjars/**").permitAll()

                // liberar H2 console para desenvolvimento
                .requestMatchers(PathRequest.toH2Console()).permitAll()

                // permitir leitura pública de fotos (ajuste conforme sua política)
                .requestMatchers(HttpMethod.GET, "/restaurantes/*/produtos/*/foto").permitAll()

                // somente ADMIN pode deletar foto
                .requestMatchers(HttpMethod.DELETE, "/restaurantes/*/produtos/*/foto").hasRole("ADMIN")

                // demais requisições autenticadas
                .anyRequest().authenticated()
            )

            // Suporte a HTTP Basic (útil em dev)
            .httpBasic(withDefaults())

            // Suporte a Resource Server JWT (opcional — aceita Bearer tokens assinados com jwtSecret)
            .oauth2ResourceServer(oauth2 -> oauth2.jwt(withDefaults()))

            // Desabilita CSRF para API REST (reavalie se usar cookies/sessions)
            .csrf(csrf -> csrf.disable())

            // Permitir iframe para H2 console
            .headers(headers -> headers.frameOptions(frameOptions -> frameOptions.sameOrigin()));

        return http.build();
    }

    // Usuários em memória para desenvolvimento/testing. Trocar em produção.
    @Bean
    public UserDetailsService users(PasswordEncoder passwordEncoder) {
        var uds = new InMemoryUserDetailsManager();

        uds.createUser(User.builder()
                .username("user")
                .password(passwordEncoder.encode("userpass"))
                .roles("USUARIO")
                .build());

        uds.createUser(User.builder()
                .username("admin")
                .password(passwordEncoder.encode("adminpass"))
                .roles("ADMIN")
                .build());

        return uds;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // JwtDecoder para validar tokens HS256 no Resource Server (DEV). Em produção, use JWKS do Auth Server.
    @Bean
    public JwtDecoder jwtDecoder() {
        byte[] secretBytes = jwtSecret.getBytes();
        SecretKeySpec secretKey = new SecretKeySpec(secretBytes, "HmacSHA256");
        return NimbusJwtDecoder.withSecretKey(secretKey).build();
    }
}