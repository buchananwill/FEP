package com.futuredyme.ServiceLayers.Hibernate.UpdateBean;

import com.cosium.spring.data.jpa.entity.graph.repository.support.EntityGraphJpaRepositoryFactoryBean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

import static com.futuredyme.ServiceLayers.Controllers.V1.PartyController.UPDATE_ACADEMIC;

@Configuration
@Profile(value = {"init", "workshop-server", "init-judd", "multiThreadBuild", UPDATE_ACADEMIC})
@EnableJpaRepositories(basePackages = "com.futuredyme", repositoryFactoryBeanClass = EntityGraphJpaRepositoryFactoryBean.class)
public class JpaConfig {
}
