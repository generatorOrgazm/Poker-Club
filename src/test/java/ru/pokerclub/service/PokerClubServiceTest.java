package ru.pokerclub.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ru.pokerclub.domain.Player;
import ru.pokerclub.repository.inmemory.InMemoryPlayerRepository;
import ru.pokerclub.repository.inmemory.InMemoryTournamentRepository;
import ru.pokerclub.repository.inmemory.InMemoryPokerTableRepository;
import ru.pokerclub.repository.inmemory.InMemoryRegistrationRepository;
import static org.junit.jupiter.api.Assertions.*;
import ru.pokerclub.domain.Tournament;
import ru.pokerclub.domain.enums.TournamentStatus;
import java.time.LocalDateTime;
import ru.pokerclub.domain.Registration;
import ru.pokerclub.domain.Table;
import ru.pokerclub.domain.enums.TableStatus;

class PokerClubServiceTest {

    private PokerClubService service;

    @BeforeEach
    void setUp() {
        service = new PokerClubService(
                new InMemoryPlayerRepository(),
                new InMemoryTournamentRepository(),
                new InMemoryPokerTableRepository(),
                new InMemoryRegistrationRepository()
        );
    }

    @Test
    void shouldAddPlayer() {
        Player player = service.addPlayer("Алексей",  22);

        assertNotNull(player.getId());
        assertEquals("Алексей", player.getName());
    }

    @Test
    void shouldFindPlayerById() {
        Player player = service.addPlayer("Иван", 25);

        Player found = service.getPlayerById(player.getId());

        assertEquals(player.getId(), found.getId());
        assertEquals("Иван", found.getName());
    }

    @Test
    void shouldReturnAllPlayers() {
        service.addPlayer("Иван", 25);
        service.addPlayer("Алексей",  22);

        assertEquals(2, service.getAllPlayers().size());
    }

    @Test
    void shouldThrowExceptionWhenPlayerNotFound() {
        assertThrows(
                IllegalArgumentException.class,
                () -> service.getPlayerById(999L)
        );
    }


    @Test
    void shouldCreateTournament() {
        Tournament tournament = service.createTournament(
                "Sunday Poker",
                LocalDateTime.of(2026, 12, 20, 18, 0),
                30
        );

        assertNotNull(tournament.getId());
        assertEquals("Sunday Poker", tournament.getName());
        assertEquals(30, tournament.getCapacity());
        assertEquals(TournamentStatus.PLANNED, tournament.getStatus());
    }

    @Test
    void shouldReturnAllTournaments() {
        service.createTournament(
                "Tournament 1",
                LocalDateTime.now(),
                20
        );

        service.createTournament(
                "Tournament 2",
                LocalDateTime.now(),
                30
        );

        assertEquals(2, service.getAllTournaments().size());
    }

    @Test
    void shouldChangeTournamentStatus() {
        Tournament tournament = service.createTournament(
                "Test Tournament",
                LocalDateTime.now(),
                20
        );

        service.changeTournamentStatus(
                tournament.getId(),
                TournamentStatus.ACTIVE
        );

        assertEquals(
                TournamentStatus.ACTIVE,
                service.getTournamentById(tournament.getId()).getStatus()
        );
    }

    @Test
    void shouldThrowExceptionWhenTournamentNotFound() {
        assertThrows(
                IllegalArgumentException.class,
                () -> service.getTournamentById(999L)
        );
    }


    @Test
    void shouldRegisterPlayerForTournament() {
        Player player = service.addPlayer("Алексей", 22);

        Tournament tournament = service.createTournament(
                "Sunday Poker",
                LocalDateTime.now(),
                20
        );

        Registration registration = service.registerPlayer(
                player.getId(),
                tournament.getId()
        );

        assertNotNull(registration.getId());
        assertEquals(player.getId(), registration.getPlayerId());
        assertEquals(tournament.getId(), registration.getTournamentId());
    }

    @Test
    void shouldReturnTournamentRegistrations() {
        Player player = service.addPlayer("Иван",  25);

        Tournament tournament = service.createTournament(
                "Sunday Poker",
                LocalDateTime.now(),
                20
        );

        service.registerPlayer(player.getId(), tournament.getId());

        assertEquals(
                1,
                service.getTournamentRegistrations(tournament.getId()).size()
        );
    }

    @Test
    void shouldNotRegisterPlayerTwice() {
        Player player = service.addPlayer("Иван",  25);

        Tournament tournament = service.createTournament(
                "Sunday Poker",
                LocalDateTime.now(),
                20
        );

        service.registerPlayer(player.getId(), tournament.getId());

        assertThrows(
                IllegalArgumentException.class,
                () -> service.registerPlayer(player.getId(), tournament.getId())
        );
    }

    @Test
    void shouldNotRegisterPlayerForCancelledTournament() {
        Player player = service.addPlayer("Иван",  25);

        Tournament tournament = service.createTournament(
                "Cancelled Tournament",
                LocalDateTime.now(),
                20
        );

        service.changeTournamentStatus(
                tournament.getId(),
                TournamentStatus.CANCELLED
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.registerPlayer(player.getId(), tournament.getId())
        );
    }


    @Test
    void shouldNotRegisterPlayerWhenTournamentIsFull() {
        Player firstPlayer = service.addPlayer("Иван", 25);
        Player secondPlayer = service.addPlayer("Алексей", 22);
        Player thirdPlayer = service.addPlayer("Дмитрий", 24);
        Player fourthPlayer = service.addPlayer("Сергей", 26);
        Player fifthPlayer = service.addPlayer("Андрей", 23);
        Player sixthPlayer = service.addPlayer("Михаил", 21);

        Tournament tournament = service.createTournament(
                "Small Tournament",
                LocalDateTime.now().plusDays(1),
                5
        );

        service.registerPlayer(firstPlayer.getId(), tournament.getId());
        service.registerPlayer(secondPlayer.getId(), tournament.getId());
        service.registerPlayer(thirdPlayer.getId(), tournament.getId());
        service.registerPlayer(fourthPlayer.getId(), tournament.getId());
        service.registerPlayer(fifthPlayer.getId(), tournament.getId());

        assertThrows(
                IllegalArgumentException.class,
                () -> service.registerPlayer(sixthPlayer.getId(), tournament.getId())
        );
    }



    @Test
    void shouldCancelRegistration() {
        Player player = service.addPlayer("Иван",  25);

        Tournament tournament = service.createTournament(
                "Sunday Poker",
                LocalDateTime.now(),
                20
        );

        Registration registration = service.registerPlayer(
                player.getId(),
                tournament.getId()
        );

        service.cancelRegistration(registration.getId());

        assertTrue(
                service.getTournamentRegistrations(tournament.getId()).isEmpty()
        );
    }

    @Test
    void shouldThrowExceptionWhenRegistrationNotFound() {
        assertThrows(
                IllegalArgumentException.class,
                () -> service.cancelRegistration(999L)
        );
    }

    @Test
    void shouldAddPokerTable() {
        Table table = service.addPokerTable(1, 6);

        assertNotNull(table.getId());
        assertEquals(1, table.getNumber());
        assertEquals(6, table.getCapacity());
        assertEquals(TableStatus.AVAILABLE, table.getStatus());
    }

    @Test
    void shouldChangePokerTableStatus() {
        Table table = service.addPokerTable(1, 6);

        service.changeTableStatus(table.getId(), TableStatus.OCCUPIED);

        assertEquals(
                TableStatus.OCCUPIED,
                service.getAllPokerTables().get(0).getStatus()
        );
    }

    @Test
    void shouldNotDeletePlayerWithRegistrations() {
        Player player = service.addPlayer("Иван",  20);

        Tournament tournament = service.createTournament(
                "Турнир №1",
                LocalDateTime.now().plusDays(1),
                10
        );

        service.registerPlayer(player.getId(), tournament.getId());

        assertThrows(
                IllegalArgumentException.class,
                () -> service.deletePlayer(player.getId())
        );
    }
}
