package ru.pokerclub.cli;

import ru.pokerclub.service.PokerClubService;
import java.util.Scanner;


public class PokerClubCLI {
    private final Scanner scanner;
    private final PlayerMenu playerMenu;
    private final TournamentMenu tournamentMenu;
    private final TableMenu tableMenu;
    private final RegistrationMenu registrationMenu;

    public PokerClubCLI(PokerClubService service) {
        this.scanner = new Scanner(System.in);

        this.playerMenu = new PlayerMenu(service, scanner);
        this.tournamentMenu = new TournamentMenu(service, scanner);
        this.tableMenu = new TableMenu(service, scanner);
        this.registrationMenu = new RegistrationMenu(service, scanner);
    }

    public void start() {
        while (true) {
            System.out.println("\n========== POKER CLUB ФНВ ==========");
            System.out.println("1. Управление игроками");
            System.out.println("2. Управление турнирами");
            System.out.println("3. Управление покерными столами");
            System.out.println("4. Управление регистрациями");
            System.out.println("0. Выход");
            System.out.print("Выберите действие: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1" -> playerMenu.show();
                case "2" -> tournamentMenu.show();
                case "3" -> tableMenu.show();
                case "4" -> registrationMenu.show();
                case "0" -> {
                    System.out.println("Адиос!");
                    return;
                }
                default -> System.out.println("Неверный выбор");
            }
        }
    }
}
