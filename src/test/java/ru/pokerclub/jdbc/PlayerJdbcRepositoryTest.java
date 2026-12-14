package ru.pokerclub.jdbc;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.pokerclub.domain.Player;

import java.sql.Connection;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class PlayerJdbcRepositoryTest {

    private Database database;
    private PlayerJdbcRepository repository;

    @BeforeEach
    void setUp() throws Exception {
        database = new Database("TEST_DB_URL");
        database.initializeSchema();

        repository = new PlayerJdbcRepository(database);

        // Очищаем тестовые данные перед каждым тестом
        try (Connection connection = database.getConnection();
             Statement statement = connection.createStatement()) {

            statement.executeUpdate("DELETE FROM registrations");
            statement.executeUpdate("DELETE FROM players");
        }
    }

    @Test
    void shouldSavePlayer() {
        Player player = new Player("TestPlayer", 20);

        Player savedPlayer = repository.save(player);

        assertNotNull(savedPlayer.getId());
        assertEquals("TestPlayer", savedPlayer.getName());
        assertEquals(20, savedPlayer.getAge());
    }

    @Test
    void shouldFindPlayerById() {
        Player savedPlayer = repository.save(
                new Player("TestPlayer", 20)
        );

        Optional<Player> foundPlayer =
                repository.findById(savedPlayer.getId());

        assertTrue(foundPlayer.isPresent());
        assertEquals("TestPlayer", foundPlayer.get().getName());
    }

    @Test
    void shouldFindAllPlayers() {
        repository.save(new Player("Player1", 20));
        repository.save(new Player("Player2", 25));

        List<Player> players = repository.findAll();

        assertEquals(2, players.size());
    }

    @Test
    void shouldDeletePlayer() {
        Player savedPlayer = repository.save(
                new Player("TestPlayer", 20)
        );

        repository.deleteById(savedPlayer.getId());

        Optional<Player> foundPlayer =
                repository.findById(savedPlayer.getId());

        assertTrue(foundPlayer.isEmpty());
    }
}
