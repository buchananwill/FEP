package com.futuredyme.ServiceLayers.Hibernate.UpdateBean;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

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
