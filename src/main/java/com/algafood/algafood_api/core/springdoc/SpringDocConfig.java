package com.algafood.algafood_api.core.springdoc;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
    info = @Info(
        title = "AlgaFood API",
        version = "1.0.0",
        description = "API para gestão de restaurantes e pedidos"
    )
)
public class SpringDocConfig {
    // Esta classe garante que o SpringDoc carregue a definição básica da API.
}