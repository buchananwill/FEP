package com.futuredyme.ServiceLayers.Database.Hibernate.Beans;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration
@Profile("init")
@EnableJpaRepositories(basePackages = "com.futuredyme.Data.Generic.WorkScheduling.Repositories")
public class JpaConfig {
}
