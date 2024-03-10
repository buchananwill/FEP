package com.futuredyme.ServiceLayers.Hibernate.BuildBeans;

import com.futuredyme.ServiceLayers.Hibernate.HibernateDatabaseAccess;
import org.hibernate.SessionFactory;

//@Configuration
//@Profile("multiThreadBuild")
public class HibernateDataMultiThreadBuildConfig {

//    @Bean
//    @Primary
    public SessionFactory sessionFactory() {
        return HibernateDatabaseAccess.getUpdateSessionFactory();
    }
}
