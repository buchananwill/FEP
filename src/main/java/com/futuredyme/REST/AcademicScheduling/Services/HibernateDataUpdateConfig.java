package com.futuredyme.REST.AcademicScheduling.Services;

import com.futuredyme.Data.HibernateDatabaseAccess;
import org.hibernate.SessionFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class HibernateDataUpdateConfig {

    @Bean
    public SessionFactory sessionFactory() {
        return HibernateDatabaseAccess.getUpdateSessionFactory();
    }
}
