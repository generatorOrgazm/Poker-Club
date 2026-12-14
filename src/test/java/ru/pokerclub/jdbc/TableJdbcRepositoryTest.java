package ru.pokerclub.jdbc;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.pokerclub.domain.Table;
import ru.pokerclub.domain.enums.TableStatus;

import java.sql.Connection;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class TableJdbcRepositoryTest {

    private Database database;
    private TableJdbcRepository repository;

    @BeforeEach
    void setUp() throws Exception {
        database = new Database("TEST_DB_URL");
        database.initializeSchema();

        repository = new TableJdbcRepository(database);

        try (Connection connection = database.getConnection();
             Statement statement = connection.createStatement()) {

            statement.executeUpdate("DELETE FROM registrations");
            statement.executeUpdate("DELETE FROM poker_tables");
        }
    }

    @Test
    void shouldSaveTable() {
        Table table = new Table(1, 6);

        Table saved = repository.save(table);

        assertNotNull(saved.getId());
        assertEquals(1, saved.getNumber());
        assertEquals(6, saved.getCapacity());
        assertEquals(TableStatus.AVAILABLE, saved.getStatus());
    }

    @Test
    void shouldFindTableById() {
        Table saved = repository.save(new Table(1, 6));

        Optional<Table> found = repository.findById(saved.getId());

        assertTrue(found.isPresent());
        assertEquals(1, found.get().getNumber());
    }

    @Test
    void shouldFindAllTables() {
        repository.save(new Table(1, 6));
        repository.save(new Table(2, 8));

        List<Table> tables = repository.findAll();

        assertEquals(2, tables.size());
    }

    @Test
    void shouldDeleteTable() {
        Table saved = repository.save(new Table(1, 6));

        repository.deleteById(saved.getId());

        Optional<Table> found = repository.findById(saved.getId());

        assertTrue(found.isEmpty());
    }

    @Test
    void shouldUpdateTable() {
        Table saved = repository.save(new Table(1, 6));

        saved.setStatus(TableStatus.OCCUPIED);

        Table updated = repository.save(saved);

        assertEquals(saved.getId(), updated.getId());
        assertEquals(TableStatus.OCCUPIED, updated.getStatus());
    }
}
