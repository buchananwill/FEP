package com.futuredyme.ServiceLayers.Database.Hibernate.UpdateBean;

import com.futuredyme.ServiceLayers.Database.Hibernate.HibernateDatabaseAccess;
import org.hibernate.SessionFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.orm.hibernate5.LocalSessionFactoryBean;

import static com.futuredyme.ServiceLayers.Controllers.Generic.PartyController.UPDATE_ACADEMIC;

@Configuration
@Profile(UPDATE_ACADEMIC)
public class HibernateDataUpdateConfig {

//    @Bean
//    @Primary
//    public SessionFactory sessionFactory() {
//        return HibernateDatabaseAccess.getUpdateSessionFactory();
//    }


}
