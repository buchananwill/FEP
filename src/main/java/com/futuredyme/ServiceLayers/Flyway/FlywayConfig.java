package com.futuredyme.ServiceLayers.Flyway;

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.configuration.FluentConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

@Configuration
public class FlywayConfig {

    private final DataSource dataSource;

    public FlywayConfig(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Bean(initMethod = "migrate")
    public Flyway flyway() {
        return getFluentConfiguration()
                .load();
    }

    private FluentConfiguration getFluentConfiguration() {
        return Flyway.configure()
                .baselineOnMigrate(true)
                .baselineVersion("1")
                .dataSource(dataSource);
    }

    public Flyway flyway(String migrationsLocation) {
        return getFluentConfiguration()
                .cleanDisabled(false)
                .locations(migrationsLocation)
                .load();
    }
}
