package ru.pokerclub.jdbc;

import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.assertTrue;

class DatabaseIntegrationTest {

    @Test
    void shouldConnectToTestDatabaseAndFindPlayersTable() throws Exception {
        Database database = new Database("TEST_DB_URL");
        database.initializeSchema();

        try (Connection connection = database.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(
                     "SELECT to_regclass('public.players')"
             )) {

            assertTrue(resultSet.next());
            assertTrue(resultSet.getString(1) != null);
        }
    }
}
