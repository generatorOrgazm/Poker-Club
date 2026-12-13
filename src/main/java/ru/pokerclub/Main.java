
package ru.pokerclub;

import ru.pokerclub.cli.PokerClubCLI;
import ru.pokerclub.repository.inmemory.InMemoryPlayerRepository;
import ru.pokerclub.repository.inmemory.InMemoryTournamentRepository;
import ru.pokerclub.repository.inmemory.InMemoryPokerTableRepository;
import ru.pokerclub.repository.inmemory.InMemoryRegistrationRepository;
import ru.pokerclub.service.PokerClubService;

public class Main {

    public static void main(String[] args) {

        InMemoryPlayerRepository playerRepository =
                new InMemoryPlayerRepository();

        InMemoryTournamentRepository tournamentRepository =
                new InMemoryTournamentRepository();

        InMemoryPokerTableRepository pokerTableRepository =
                new InMemoryPokerTableRepository();

        InMemoryRegistrationRepository registrationRepository =
                new InMemoryRegistrationRepository();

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
