package com.futuredyme.ServiceLayers.Security;

import org.springframework.jdbc.datasource.AbstractDataSource;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class SchemaRoutingDataSource extends AbstractDataSource {

    private final DataSource delegate;

    public SchemaRoutingDataSource(DataSource delegate) {
        System.out.println("Data source created");
        this.delegate = delegate;
    }

    @Override
    public Connection getConnection() throws SQLException {
        Connection connection = delegate.getConnection();
        setSchemaOnConnection(connection);
        return connection;
    }

    @Override
    public Connection getConnection(String username, String password) throws SQLException {
        Connection connection = delegate.getConnection(username, password);
        setSchemaOnConnection(connection);
        return connection;
    }

    private void setSchemaOnConnection(Connection connection) throws SQLException {
        System.out.println("Setting schema.");
        String schema = SchemaContextHolder.getSchema();
        System.out.printf("Schema is: %s%n", schema);
        if (schema != null) {
            try (Statement stmt = connection.createStatement()) {
                stmt.execute("SET SCHEMA '" + schema + "'");
            }
        }
    }
}
