
package ru.pokerclub.jdbc;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Database {

    private final String url;
    private final String username;
    private final String password;

    public Database() {
        this("DB_URL");
    }

    public Database(String urlVariable) {
        this.url = getRequiredEnvironmentVariable(urlVariable);
        this.username = getRequiredEnvironmentVariable("DB_USER");
        this.password = getRequiredEnvironmentVariable("DB_PASSWORD");
    }

    private String getRequiredEnvironmentVariable(String name) {
        String value = System.getenv(name);

        if (value == null || value.isBlank()) {
            throw new IllegalStateException(
                    "Environment variable " + name + " is not set"
            );
        }

        return value;
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }

    public void initializeSchema() {
        String sql;

        try (InputStream input = getClass()
                .getClassLoader()
                .getResourceAsStream("db/schema.sql")) {

            if (input == null) {
                throw new IllegalStateException("schema.sql not found");
            }

            sql = new String(input.readAllBytes(), StandardCharsets.UTF_8);

        } catch (IOException e) {
            throw new IllegalStateException("Cannot read schema.sql", e);
        }

        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {

            connection.setAutoCommit(false);

            try {
                for (String query : sql.split(";")) {
                    if (!query.isBlank()) {
                        statement.execute(query.trim());
                    }
                }

                connection.commit();

            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Database initialization failed", e
            );
        }
    }
}
