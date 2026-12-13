package ru.pokerclub.cli;

import ru.pokerclub.domain.Tournament;
import ru.pokerclub.domain.enums.TournamentStatus;
import ru.pokerclub.service.PokerClubService;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class TournamentMenu {
    private final PokerClubService service;
    private final Scanner scanner;

    private final DateTimeFormatter formatter =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    public TournamentMenu(PokerClubService service, Scanner scanner) {
        this.service = service;
        this.scanner = scanner;
    }

    public void show() {
        while (true) {
            System.out.println("\n(☞ﾟヮﾟ)☞ Управление турнирами ☜(ﾟヮﾟ☜)");
            System.out.println("1. Создать турнир");
            System.out.println("2. Показать все турниры");
            System.out.println("3. Найти турнир по ID");
            System.out.println("4. Изменить статус турнира");
            System.out.println("0. Назад");
            System.out.print("Выберите действие: ");

            String choice = scanner.nextLine();

            try {
                switch (choice) {
                    case "1" -> createTournament();
                    case "2" -> showAllTournaments();
                    case "3" -> findTournament();
                    case "4" -> changeTournamentStatus();
                    case "0" -> {
                        return;
                    }
                    default -> System.out.println("Неверный выбор!");
                }
            } catch (IllegalArgumentException | DateTimeParseException e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
    }


    private void createTournament() {
        System.out.print("Введите название турнира: ");
        String name = scanner.nextLine();

        System.out.print("Введите дату турнира (дд.мм.гггг): ");
        String dateInput = scanner.nextLine();

        System.out.print("Введите время начала (чч:мм): ");
        String timeInput = scanner.nextLine();

        LocalDateTime startTime = LocalDateTime.parse(
                dateInput + " " + timeInput,
                formatter
        );

        System.out.print("Введите количество мест(мин 4): ");
        int capacity = Integer.parseInt(scanner.nextLine());


        Tournament tournament =
                service.createTournament(name, startTime, capacity);

        System.out.println(
                "Турнир создан, ID: " + tournament.getId()
        );
    }


    private void showAllTournaments() {
        System.out.println("\n(☞ﾟヮﾟ)☞ Список турниров ☜(ﾟヮﾟ☜)");

        for (Tournament tournament : service.getAllTournaments()) {
            printTournament(tournament);
        }
    }

    private void findTournament() {
        System.out.print("Введите ID турнира: ");
        Long id = Long.parseLong(scanner.nextLine());
        Tournament tournament = service.getTournamentById(id);
        printTournament(tournament);
    }


    private void changeTournamentStatus() {
        System.out.print("Введите ID турнира: ");
        Long id = Long.parseLong(scanner.nextLine());

        System.out.println("\nВыберите новый статус:");
        System.out.println("1. Запланирован");
        System.out.println("2. Активен");
        System.out.println("3. Завершён");
        System.out.println("4. Отменён");
        TournamentStatus status;

        while (true) {
            String choice = scanner.nextLine();

            switch (choice) {
                case "1" -> status = TournamentStatus.PLANNED;
                case "2" -> status = TournamentStatus.ACTIVE;
                case "3" -> status = TournamentStatus.COMPLETED;
                case "4" -> status = TournamentStatus.CANCELLED;
                default -> {
                    System.out.println("Ошибка: выберите число от 1 до 4");
                    continue;
                }
            }
            break;
        }
        service.changeTournamentStatus(id, status);
        System.out.println("Статус изменен");
    }


    private void printTournament(Tournament tournament) {
        System.out.println("ID: " + tournament.getId());
        System.out.println("Название: " + tournament.getName());
        System.out.println(
                "Дата: " + tournament.getStartTime().format(formatter)
        );
        System.out.println("Количество мест: " + tournament.getCapacity());
        System.out.println("Статус: " + tournament.getStatus());
    }
}
