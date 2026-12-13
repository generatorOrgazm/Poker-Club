package ru.pokerclub.cli;

import ru.pokerclub.domain.Player;
import ru.pokerclub.service.PokerClubService;
import java.util.Scanner;

public class PlayerMenu {
    private final PokerClubService service;
    private final Scanner scanner;

    public PlayerMenu(PokerClubService service, Scanner scanner) {
        this.service = service;
        this.scanner = scanner;
    }

    public void show() {
        while (true) {
            System.out.println("\nO(∩_∩)O Управление игроками O(∩_∩)O");
            System.out.println("1. Добавить игрока");
            System.out.println("2. Показать всех игроков");
            System.out.println("3. Найти игрока по ID");
            System.out.println("4. Удалить игрока");
            System.out.println("0. Назад");
            System.out.print("Выберите действие: ");

            String choice = scanner.nextLine();

            try {
                switch (choice) {
                    case "1" -> addPlayer();
                    case "2" -> showAllPlayers();
                    case "3" -> findPlayer();
                    case "4" -> deletePlayer();
                    case "0" -> {
                        return;
                    }
                    default -> System.out.println("нет такого варианта");
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
    }

    private void addPlayer() {
        System.out.print("Введите имя: ");
        String name = scanner.nextLine();

        System.out.print("Введите возраст: ");
        int age = Integer.parseInt(scanner.nextLine());

        Player player = service.addPlayer(name, age);
        System.out.println("Игрок успешно добавлен! ID: " + player.getId());
    }

    private void showAllPlayers() {
        System.out.println("\nO(∩_∩)O Список игроков O(∩_∩)O");

        for (Player player : service.getAllPlayers()) {
            System.out.println(
                    "ID: " + player.getId()
                            + ", Имя: " + player.getName()
                            + ", Возраст: " + player.getAge()
            );
        }
    }

    private void findPlayer() {
        System.out.print("Введите ID игрока: ");
        Long id = Long.parseLong(scanner.nextLine());

        Player player = service.getPlayerById(id);

        System.out.println("ID: " + player.getId());
        System.out.println("Имя: " + player.getName());
        System.out.println("Возраст: " + player.getAge());
    }

    private void deletePlayer() {
        System.out.print("Введите ID игрока для удаления: ");
        Long id = Long.parseLong(scanner.nextLine());
        service.deletePlayer(id);
        System.out.println("Игрок удалён");
    }
}
