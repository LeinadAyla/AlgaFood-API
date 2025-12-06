package com.algafood.algafood_api.core.flyway;

import javax.sql.DataSource;

import org.flywaydb.core.Flyway;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FlywayConfig {

    @Bean(initMethod = "migrate")
    public Flyway flyway(DataSource dataSource) {
        return Flyway.configure()
                .dataSource(dataSource)
                .schemas("algafood")
                .locations("classpath:db/migration")
                .baselineOnMigrate(true)
                // Não force o driver nem tipo de banco; deixe o DataSource resolver
                .load();
    }
}
