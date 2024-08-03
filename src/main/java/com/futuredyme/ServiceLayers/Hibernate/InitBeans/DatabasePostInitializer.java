package com.futuredyme.ServiceLayers.Hibernate.InitBeans;

import jakarta.annotation.PostConstruct;
import org.hibernate.Transaction;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.Statement;
import java.util.Objects;

@Component
@Profile({"init", "init-judd"})
public class DatabasePostInitializer {
    private final DataSource dataSource;
    private final String SQL_SCRIPT_RESOURCE = System.getenv("SQL_SCRIPT_RESOURCE");

    public DatabasePostInitializer(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public void runSqlScripts() {
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {

            // Load SQL script
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(Objects.requireNonNull(getClass().getResourceAsStream(SQL_SCRIPT_RESOURCE))))) {

                StringBuilder sql = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sql.append(line).append("\n");
                }

                // Execute the SQL script
                statement.execute(sql.toString());
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to execute SQL scripts", e);
        }
    }

    @PostConstruct
    public void initialize() {
        try {
            runSqlScripts(); // Run custom SQL scripts
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Initialization failed", e);
        }
    }
}
