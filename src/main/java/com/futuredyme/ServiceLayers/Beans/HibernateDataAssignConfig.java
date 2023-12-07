package com.futuredyme.ServiceLayers.Beans;

import com.futuredyme.ServiceLayers.HibernateDatabaseAccess;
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
