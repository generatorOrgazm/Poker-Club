package ru.pokerclub.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ru.pokerclub.domain.Player;
import ru.pokerclub.domain.Tournament;
import ru.pokerclub.domain.enums.TournamentStatus;
import ru.pokerclub.jdbc.Database;
import ru.pokerclub.jdbc.PlayerJdbcRepository;
import ru.pokerclub.jdbc.TournamentJdbcRepository;
import ru.pokerclub.jdbc.TableJdbcRepository;
import ru.pokerclub.jdbc.RegistrationJdbcRepository;

import java.sql.Connection;
import java.sql.Statement;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class PokerClubServiceJdbcTest {

    private Database database;
    private PokerClubService service;

    @BeforeEach
    void setUp() throws Exception {
        database = new Database("TEST_DB_URL");
        database.initializeSchema();

        try (Connection connection = database.getConnection();
             Statement statement = connection.createStatement()) {

            statement.executeUpdate("DELETE FROM registrations");
            statement.executeUpdate("DELETE FROM poker_tables");
            statement.executeUpdate("DELETE FROM players");
            statement.executeUpdate("DELETE FROM tournaments");
        }

        service = new PokerClubService(
                new PlayerJdbcRepository(database),
                new TournamentJdbcRepository(database),
                new TableJdbcRepository(database),
                new RegistrationJdbcRepository(database)
        );
    }

    @Test
    void shouldNotRegisterPlayerTwice() {
        Player player = service.addPlayer("Иван", 25);

        Tournament tournament = service.createTournament(
                "Test Tournament", LocalDateTime.now(), 20
        );

        service.registerPlayer(player.getId(), tournament.getId());

        assertThrows(
                IllegalArgumentException.class,
                () -> service.registerPlayer(player.getId(), tournament.getId())
        );
    }

    @Test
    void shouldNotRegisterPlayerForCancelledTournament() {
        Player player = service.addPlayer("Иван", 25);

        Tournament tournament = service.createTournament(
                "Cancelled Tournament", LocalDateTime.now(), 20
        );

        service.changeTournamentStatus(
                tournament.getId(), TournamentStatus.CANCELLED
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.registerPlayer(player.getId(), tournament.getId())
        );
    }

    @Test
    void shouldNotRegisterPlayerWhenTournamentIsFull() {
        Player first = service.addPlayer("Иван", 20);
        Player second = service.addPlayer("Алексей", 21);
        Player third = service.addPlayer("Дмитрий", 22);
        Player fourth = service.addPlayer("Сергей", 23);
        Player fifth = service.addPlayer("Андрей", 24);
        Player sixth = service.addPlayer("Михаил", 25);

        Tournament tournament = service.createTournament(
                "Small Tournament", LocalDateTime.now(), 5
        );

        service.registerPlayer(first.getId(), tournament.getId());
        service.registerPlayer(second.getId(), tournament.getId());
        service.registerPlayer(third.getId(), tournament.getId());
        service.registerPlayer(fourth.getId(), tournament.getId());
        service.registerPlayer(fifth.getId(), tournament.getId());

        assertThrows(
                IllegalArgumentException.class,
                () -> service.registerPlayer(sixth.getId(), tournament.getId())
        );
    }

    @Test
    void shouldNotDeletePlayerWithRegistrations() {
        Player player = service.addPlayer("Иван", 20);

        Tournament tournament = service.createTournament(
                "Test Tournament", LocalDateTime.now(), 10
        );

        service.registerPlayer(player.getId(), tournament.getId());

        assertThrows(
                IllegalArgumentException.class,
                () -> service.deletePlayer(player.getId())
        );
    }

    @Test
    void shouldNotAddPlayerYoungerThan18() {
        assertThrows(
                IllegalArgumentException.class,
                () -> service.addPlayer("Несовершеннолетний", 17)
        );
    }
}
