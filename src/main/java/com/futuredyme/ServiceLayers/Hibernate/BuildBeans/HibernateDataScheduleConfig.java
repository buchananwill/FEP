package com.futuredyme.ServiceLayers.Hibernate.BuildBeans;

import com.futuredyme.ServiceLayers.Hibernate.HibernateDatabaseAccess;
import org.hibernate.SessionFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("build-schedules")
public class HibernateDataScheduleConfig {

    @Bean
    public SessionFactory sessionFactory() {
        return HibernateDatabaseAccess.getUpdateSessionFactory();
    }
}
