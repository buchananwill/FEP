package com.futuredyme.ServiceLayers.Database.Hibernate.UpdateBean;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

import static com.futuredyme.ServiceLayers.Controllers.Generic.PartyController.UPDATE_ACADEMIC;

@Configuration
@Profile(value = {"init", "workshop-server", "init-judd", "multiThreadBuild", UPDATE_ACADEMIC})
@EnableJpaRepositories(basePackages = "com.futuredyme")
public class JpaConfig {
}
