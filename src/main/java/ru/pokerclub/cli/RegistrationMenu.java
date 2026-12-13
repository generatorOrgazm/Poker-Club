package ru.pokerclub.cli;

import ru.pokerclub.domain.Player;
import ru.pokerclub.domain.Registration;
import ru.pokerclub.service.PokerClubService;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

public class RegistrationMenu {
    private final PokerClubService service;
    private final Scanner scanner;

    public RegistrationMenu(PokerClubService service, Scanner scanner) {
        this.service = service;
        this.scanner = scanner;
    }

    public void show() {
        while (true) {
            System.out.println("\n╰(*°▽°*)╯ Управление регистрациями ╰(*°▽°*)╯");
            System.out.println("1. Записать игрока на турнир");
            System.out.println("2. Показать участников турнира");
            System.out.println("3. Отменить регистрацию");
            System.out.println("0. Назад");
            System.out.print("Выберите действие: ");

            String choice = scanner.nextLine();

            try {
                switch (choice) {
                    case "1" -> registerPlayer();
                    case "2" -> showTournamentParticipants();
                    case "3" -> cancelRegistration();
                    case "0" -> {
                        return;
                    }
                    default -> System.out.println("Неверный выбор!");
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
    }

    private void registerPlayer() {
        System.out.print("Введите ID игрока: ");
        Long playerId = Long.parseLong(scanner.nextLine());

        System.out.print("Введите ID турнира: ");
        Long tournamentId = Long.parseLong(scanner.nextLine());

        Registration registration =
                service.registerPlayer(playerId, tournamentId);

        System.out.println(
                "Игрок успешно зарегистрирован, ID: "
                        + registration.getId()
        );
    }

    private void showTournamentParticipants() {
        System.out.print("Введите ID турнира: ");
        Long tournamentId = Long.parseLong(scanner.nextLine());

        System.out.println("\n╰(*°▽°*)╯ Участники турнира ╰(*°▽°*)╯");

        for (Registration registration :
                service.getTournamentRegistrations(tournamentId)) {
            Player player = service.getPlayerById(
                    registration.getPlayerId()
            );
            System.out.println("ID игрока: " + player.getId());
            System.out.println("Имя: " + player.getName());
            System.out.println(
                    "Дата регистрации: "
                            + registration.getRegisteredAt().format(
                            DateTimeFormatter.ofPattern(
                                    "dd.MM.yyyy HH:mm"
                            )
                    )
            );
        }
    }

    private void cancelRegistration() {
        System.out.print("Введите ID регистрации: ");
        Long registrationId = Long.parseLong(scanner.nextLine());

        service.cancelRegistration(registrationId);

        System.out.println("Регистрация отменена");
    }
}
