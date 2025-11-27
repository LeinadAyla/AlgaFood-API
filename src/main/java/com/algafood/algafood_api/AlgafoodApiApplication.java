package com.algafood.algafood_api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
// import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

// Mantenha este import para que o CustomJpaRepositoryImpl.class possa ser referenciado no @EnableJpaRepositories
import com.algafood.algafood_api.domain.repository.CustomJpaRepositoryImpl; 

@SpringBootApplication
@EnableJpaRepositories(repositoryBaseClass = CustomJpaRepositoryImpl.class) // ✅ AJUSTE CRÍTICO RE-ADICIONADO
public class AlgafoodApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(AlgafoodApiApplication.class, args);
    }

    // /**
    //  * Registra o módulo Jackson customizado.
    //  * O Spring o injetará no ObjectMapper para customizar a serialização de objetos.
    //  * @return O módulo de customização do Jackson.
    //  */
    // // @Bean
    // // public JacksonMixinModule jacksonMixinModule() {
    // //     return new JacksonMixinModule();
    // // }
}