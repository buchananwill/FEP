package com.futuredyme.ServiceLayers.AcademicScheduling.Services;

import com.futuredyme.ServiceLayers.HibernateDatabaseAccess;
import org.hibernate.SessionFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("init")
public class HibernateDataInitConfig {

    @Bean
    public SessionFactory sessionFactory() {
        return HibernateDatabaseAccess.getDropAndCreateSession();
    }

}
