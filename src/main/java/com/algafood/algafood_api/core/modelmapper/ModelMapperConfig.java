package com.algafood.algafood_api.core.modelmapper;

import org.modelmapper.ModelMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ModelMapperConfig {

    // Cria e disponibiliza o ModelMapper como um Bean gerenciado pelo Spring
    @Bean
    public ModelMapper modelMapper() {
        return new ModelMapper();
    }
}