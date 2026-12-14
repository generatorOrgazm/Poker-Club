package ru.pokerclub.jdbc;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.pokerclub.domain.Tournament;
import ru.pokerclub.domain.enums.TournamentStatus;

import java.sql.Connection;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class TournamentJdbcRepositoryTest {

    private Database database;
    private TournamentJdbcRepository repository;

    @BeforeEach
    void setUp() throws Exception {
        database = new Database("TEST_DB_URL");
        database.initializeSchema();

        repository = new TournamentJdbcRepository(database);

        try (Connection connection = database.getConnection();
             Statement statement = connection.createStatement()) {

            statement.executeUpdate("DELETE FROM registrations");
            statement.executeUpdate("DELETE FROM tournaments");
        }
    }

    @Test
    void shouldSaveTournament() {
        Tournament tournament = new Tournament(
                "Test Tournament",
                LocalDateTime.of(2026, 12, 14, 18, 0),
                20
        );

        Tournament saved = repository.save(tournament);

        assertNotNull(saved.getId());
        assertEquals("Test Tournament", saved.getName());
        assertEquals(20, saved.getCapacity());
        assertEquals(TournamentStatus.PLANNED, saved.getStatus());
    }

    @Test
    void shouldFindTournamentById() {
        Tournament saved = repository.save(
                new Tournament("Test Tournament", LocalDateTime.now(), 20)
        );

        Optional<Tournament> found = repository.findById(saved.getId());

        assertTrue(found.isPresent());
        assertEquals("Test Tournament", found.get().getName());
    }

    @Test
    void shouldFindAllTournaments() {
        repository.save(
                new Tournament("Tournament 1", LocalDateTime.now(), 20)
        );
        repository.save(
                new Tournament("Tournament 2", LocalDateTime.now(), 30)
        );

        List<Tournament> tournaments = repository.findAll();

        assertEquals(2, tournaments.size());
    }

    @Test
    void shouldDeleteTournament() {
        Tournament saved = repository.save(
                new Tournament("Test Tournament", LocalDateTime.now(), 20)
        );

        repository.deleteById(saved.getId());

        Optional<Tournament> found = repository.findById(saved.getId());

        assertTrue(found.isEmpty());
    }

    @Test
    void shouldUpdateTournament() {
        Tournament saved = repository.save(
                new Tournament("Old Name", LocalDateTime.now(), 20)
        );

        saved.setStatus(TournamentStatus.ACTIVE);

        Tournament updated = repository.save(saved);

        assertEquals(saved.getId(), updated.getId());
        assertEquals(TournamentStatus.ACTIVE, updated.getStatus());
    }
}
