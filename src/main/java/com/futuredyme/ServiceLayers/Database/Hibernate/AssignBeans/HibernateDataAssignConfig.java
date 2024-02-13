package com.futuredyme.ServiceLayers.Database.Hibernate.AssignBeans;

import com.futuredyme.ServiceLayers.Database.Hibernate.HibernateDatabaseAccess;
import org.hibernate.SessionFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("assign")
public class HibernateDataAssignConfig {

    @Bean
    public SessionFactory sessionFactory() {
        return HibernateDatabaseAccess.getUpdateSessionFactory();
    }
}
