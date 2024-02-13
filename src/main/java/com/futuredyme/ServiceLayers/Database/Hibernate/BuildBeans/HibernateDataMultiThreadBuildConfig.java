package com.futuredyme.ServiceLayers.Database.Hibernate.BuildBeans;

import com.futuredyme.ServiceLayers.Database.Hibernate.HibernateDatabaseAccess;
import org.hibernate.SessionFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("multiThreadBuild")
public class HibernateDataMultiThreadBuildConfig {

    @Bean
    public SessionFactory sessionFactory() {
        return HibernateDatabaseAccess.getUpdateSessionFactory();
    }
}
