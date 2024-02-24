package com.futuredyme.ServiceLayers.Database.Hibernate.UpdateBean;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration
@Profile(value = {"init", "workshop-server", "init-judd", "multiThreadBuild", "update-academic"})
@EnableJpaRepositories(basePackages = "com.futuredyme")
public class JpaConfig {
}
