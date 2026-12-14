package ru.pokerclub;

import ru.pokerclub.cli.PokerClubCLI;
import ru.pokerclub.jdbc.Database;
import ru.pokerclub.jdbc.PlayerJdbcRepository;
import ru.pokerclub.jdbc.TournamentJdbcRepository;
import ru.pokerclub.jdbc.TableJdbcRepository;
import ru.pokerclub.jdbc.RegistrationJdbcRepository;
import ru.pokerclub.repository.PlayerRepository;
import ru.pokerclub.repository.TournamentRepository;
import ru.pokerclub.repository.PokerTableRepository;
import ru.pokerclub.repository.RegistrationRepository;
import ru.pokerclub.repository.inmemory.InMemoryPlayerRepository;
import ru.pokerclub.repository.inmemory.InMemoryTournamentRepository;
import ru.pokerclub.repository.inmemory.InMemoryPokerTableRepository;
import ru.pokerclub.repository.inmemory.InMemoryRegistrationRepository;
import ru.pokerclub.service.PokerClubService;

public class Main {

    public static void main(String[] args) {

        PlayerRepository playerRepository;
        TournamentRepository tournamentRepository;
        PokerTableRepository pokerTableRepository;
        RegistrationRepository registrationRepository;

        if (args.length > 0 && args[0].equals("--memory")) {

            playerRepository = new InMemoryPlayerRepository();
            tournamentRepository = new InMemoryTournamentRepository();
            pokerTableRepository = new InMemoryPokerTableRepository();
            registrationRepository = new InMemoryRegistrationRepository();

            System.out.println("Storage mode: InMemory");

        } else {

            Database database = new Database();
            database.initializeSchema();

            playerRepository = new PlayerJdbcRepository(database);
            tournamentRepository = new TournamentJdbcRepository(database);
            pokerTableRepository = new TableJdbcRepository(database);
            registrationRepository = new RegistrationJdbcRepository(database);

            System.out.println("Storage mode: PostgreSQL");
        }

        PokerClubService service = new PokerClubService(
                playerRepository,
                tournamentRepository,
                pokerTableRepository,
                registrationRepository
        );

        PokerClubCLI cli = new PokerClubCLI(service);
        cli.start();
    }
}
