package com.futuredyme.ServiceLayers.Hibernate.InitBeans;

import com.futuredyme.ServiceLayers.Hibernate.HibernateDatabaseAccess;
import org.hibernate.SessionFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("_init-judd")
public class HibernateDataInitJuddConfig {

    @Bean
    public SessionFactory sessionFactory() {
        return HibernateDatabaseAccess.getDropAndCreateSession();
    }


}
