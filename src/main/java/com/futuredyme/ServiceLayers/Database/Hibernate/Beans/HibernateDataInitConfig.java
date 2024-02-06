package com.futuredyme.ServiceLayers.Database.Hibernate.Beans;

import com.futuredyme.ServiceLayers.Database.Hibernate.HibernateDatabaseAccess;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("init")
public class HibernateDataInitConfig {

    @Bean
    @Primary
    public SessionFactory sessionFactory() {
        return HibernateDatabaseAccess.getDropAndCreateSession();
    }

//    @Bean
//    public EntityManagerFactory entityManagerFactory() {return HibernateDatabaseAccess.getDropAndCreateSession();}

}
