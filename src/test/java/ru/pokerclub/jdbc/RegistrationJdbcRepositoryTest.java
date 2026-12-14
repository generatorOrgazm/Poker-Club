package ru.pokerclub.jdbc;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.pokerclub.domain.Player;
import ru.pokerclub.domain.Tournament;
import ru.pokerclub.domain.Registration;

import java.sql.Connection;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class RegistrationJdbcRepositoryTest {

    private Database database;
    private RegistrationJdbcRepository repository;
    private PlayerJdbcRepository playerRepository;
    private TournamentJdbcRepository tournamentRepository;

    private Long playerId;
    private Long tournamentId;

    @BeforeEach
    void setUp() throws Exception {
        database = new Database("TEST_DB_URL");
        database.initializeSchema();

        repository = new RegistrationJdbcRepository(database);
        playerRepository = new PlayerJdbcRepository(database);
        tournamentRepository = new TournamentJdbcRepository(database);

        try (Connection connection = database.getConnection();
             Statement statement = connection.createStatement()) {

            statement.executeUpdate("DELETE FROM registrations");
            statement.executeUpdate("DELETE FROM players");
            statement.executeUpdate("DELETE FROM tournaments");
        }

        Player player = playerRepository.save(new Player("TestPlayer", 20));
        Tournament tournament = tournamentRepository.save(
                new Tournament("Test Tournament", LocalDateTime.now(), 20)
        );

        playerId = player.getId();
        tournamentId = tournament.getId();
    }

    @Test
    void shouldSaveRegistration() {
        Registration registration = new Registration(playerId, tournamentId);

        Registration saved = repository.save(registration);

        assertNotNull(saved.getId());
        assertEquals(playerId, saved.getPlayerId());
        assertEquals(tournamentId, saved.getTournamentId());
    }

    @Test
    void shouldFindRegistrationById() {
        Registration saved = repository.save(
                new Registration(playerId, tournamentId)
        );

        Optional<Registration> found = repository.findById(saved.getId());

        assertTrue(found.isPresent());
        assertEquals(playerId, found.get().getPlayerId());
    }

    @Test
    void shouldFindAllRegistrations() {
        repository.save(new Registration(playerId, tournamentId));

        List<Registration> registrations = repository.findAll();

        assertEquals(1, registrations.size());
    }

    @Test
    void shouldFindRegistrationsByPlayerId() {
        repository.save(new Registration(playerId, tournamentId));

        List<Registration> registrations =
                repository.findByPlayerId(playerId);

        assertEquals(1, registrations.size());
        assertEquals(playerId, registrations.get(0).getPlayerId());
    }

    @Test
    void shouldFindRegistrationsByTournamentId() {
        repository.save(new Registration(playerId, tournamentId));

        List<Registration> registrations =
                repository.findByTournamentId(tournamentId);

        assertEquals(1, registrations.size());
        assertEquals(tournamentId, registrations.get(0).getTournamentId());
    }

    @Test
    void shouldDeleteRegistration() {
        Registration saved = repository.save(
                new Registration(playerId, tournamentId)
        );

        repository.deleteById(saved.getId());

        Optional<Registration> found = repository.findById(saved.getId());

        assertTrue(found.isEmpty());
    }
}
