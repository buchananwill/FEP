package com.futuredyme.ServiceLayers.Hibernate.UpdateBean;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.cfg.AvailableSettings;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.JpaVendorAdapter;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;
import java.util.Properties;

import static com.futuredyme.AcademicServer.UPDATE_ACADEMIC;


@Configuration
@Profile(value = {"update-workshop", UPDATE_ACADEMIC, "multiThreadBuild", "init-judd"})
@EnableAsync
public class LocalSessionFactoryConfig {

    private static final String DATABASE_URL = System.getenv("DB_URL");
    private static final String DATABASE_USERNAME = System.getenv("DB_USERNAME");
    private static final String DATABASE_PASSWORD = System.getenv("DB_PASSWORD");
    public static final int JUST_LESS_THAN_TWO_HOURS = 71_000_000;
    public static final int KEEPALIVE_TIME_MS_IS_30_seconds = 30_000;


    @Bean
    @Primary
    public LocalContainerEntityManagerFactoryBean entityManagerFactory(DataSource dataSource) {
        LocalContainerEntityManagerFactoryBean em = new LocalContainerEntityManagerFactoryBean();
        em.setDataSource(dataSource);
        em.setPackagesToScan(new String[] { "com.futuredyme" }); // Set your entity package

        JpaVendorAdapter vendorAdapter = new HibernateJpaVendorAdapter();
        em.setJpaVendorAdapter(vendorAdapter);

        // Set additional properties if needed
         Properties properties = new Properties();
         properties.setProperty(AvailableSettings.PHYSICAL_NAMING_STRATEGY, "org.hibernate.boot.model.naming.CamelCaseToUnderscoresNamingStrategy");
         properties.setProperty(AvailableSettings.IMPLICIT_NAMING_STRATEGY, "com.futuredyme.ServiceLayers.Hibernate.UpdateBean.CamelCaseToUnderscoresImplicitNamingStrategy");
         properties.setProperty("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect");
         em.setJpaProperties(properties);


        return em;
    }

    @Bean
    public DataSource dataSource() {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(DATABASE_URL);
        config.setUsername(DATABASE_USERNAME);
        config.setPassword(DATABASE_PASSWORD);
        config.addDataSourceProperty("cachePrepStmts", "true");
        config.addDataSourceProperty("prepStmtCacheSize", "250");
        config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
        config.setIdleTimeout(JUST_LESS_THAN_TWO_HOURS);
        config.setKeepaliveTime(KEEPALIVE_TIME_MS_IS_30_seconds);
        config.setMaxLifetime(JUST_LESS_THAN_TWO_HOURS);

        return new HikariDataSource(config);
    }




//    @Bean
//    public SessionFactory sessionFactory() {
//
//        return HibernateDatabaseAccess.getUpdateSessionFactory();
//    }

    @Bean
    public PlatformTransactionManager transactionManager(EntityManagerFactory entityManagerFactory) {
        JpaTransactionManager transactionManager = new JpaTransactionManager();
        transactionManager.setEntityManagerFactory(entityManagerFactory);
        return transactionManager;
    }




}
