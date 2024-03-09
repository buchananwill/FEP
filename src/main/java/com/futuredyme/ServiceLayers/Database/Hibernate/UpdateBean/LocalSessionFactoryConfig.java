package com.futuredyme.ServiceLayers.Database.Hibernate.UpdateBean;

import com.futuredyme.ServiceLayers.Database.Hibernate.HibernateDatabaseAccess;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.AvailableSettings;
import org.hibernate.tool.schema.Action;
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

import static com.futuredyme.ServiceLayers.Controllers.Generic.PartyController.UPDATE_ACADEMIC;


@Configuration
@Profile(value = {"update-workshop", UPDATE_ACADEMIC, "multiThreadBuild"})
@EnableAsync
public class LocalSessionFactoryConfig {

    private static final String DATABASE_URL = System.getenv("DB_URL");
    private static final String DATABASE_USERNAME = System.getenv("DB_USERNAME");
    private static final String DATABASE_PASSWORD = System.getenv("DB_PASSWORD");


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

         properties.setProperty(AvailableSettings.JAKARTA_HBM2DDL_DATABASE_ACTION, Action.ACTION_UPDATE);
         properties.setProperty("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect");
         em.setJpaProperties(properties);

        return em;
    }

    @Bean
    public DataSource dataSource() {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(DATABASE_URL); // Example: jdbc:mysql://localhost:3306/yourDatabase
        config.setUsername(DATABASE_USERNAME);
        config.setPassword(DATABASE_PASSWORD);
        config.addDataSourceProperty("cachePrepStmts", "true");
        config.addDataSourceProperty("prepStmtCacheSize", "250");
        config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");

        return new HikariDataSource(config);
    }




    @Bean

    public SessionFactory sessionFactory() {
        SessionFactory sessionFactory = HibernateDatabaseAccess.getUpdateSessionFactory();

        // For JTA properties, uncomment the following lines
        // hibernateProperties.setProperty("hibernate.transaction.coordinator_class", "jta");
        // hibernateProperties.setProperty("hibernate.connection.handling_mode", "DELAYED_ACQUISITION_AND_RELEASE_AFTER_STATEMENT");
//        sessionFactory.setHibernateProperties(hibernateProperties);
        return sessionFactory;
    }

    @Bean
    public PlatformTransactionManager transactionManager(EntityManagerFactory entityManagerFactory) {
        JpaTransactionManager transactionManager = new JpaTransactionManager();
        transactionManager.setEntityManagerFactory(entityManagerFactory);
        return transactionManager;
    }




}
