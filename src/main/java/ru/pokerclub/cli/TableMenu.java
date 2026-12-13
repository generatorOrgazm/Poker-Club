package ru.pokerclub.cli;

import ru.pokerclub.domain.Table;
import ru.pokerclub.domain.enums.TableStatus;
import ru.pokerclub.service.PokerClubService;

import java.util.Scanner;

public class TableMenu {
    private final PokerClubService service;
    private final Scanner scanner;

    public TableMenu(PokerClubService service, Scanner scanner) {
        this.service = service;
        this.scanner = scanner;
    }

    public void show() {
        while (true) {
            System.out.println("\n(╯°□°）╯︵ ┻━┻ Управление покерными столами ┻━┻︵╰(°□°╰）");
            System.out.println("1. Добавить стол");
            System.out.println("2. Показать все столы");
            System.out.println("3. Изменить статус стола");
            System.out.println("0. Назад");
            System.out.print("Выберите действие: ");

            String choice = scanner.nextLine();

            try {
                switch (choice) {
                    case "1" -> addTable();
                    case "2" -> showAllTables();
                    case "3" -> changeTableStatus();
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

    private void addTable() {
        System.out.print("Введите номер стола: ");
        int number = Integer.parseInt(scanner.nextLine());

        System.out.print("Введите вместимость стола: ");
        int capacity = Integer.parseInt(scanner.nextLine());

        Table table = service.addPokerTable(number, capacity);

        System.out.println("Стол успешно добавлен, ID: " + table.getId());
    }

    private void showAllTables() {
        System.out.println("\n(╯°□°）╯︵ ┻━┻ Список столов ┻━┻︵╰(°□°╰）");
        for (Table table : service.getAllPokerTables()) {
            printTable(table);
        }
    }

    private void changeTableStatus() {
        System.out.print("Введите ID стола: ");
        Long id = Long.parseLong(scanner.nextLine());
        System.out.println("\nВыберите новый статус:");
        System.out.println("1. Свободен");
        System.out.println("2. Занят");
        TableStatus status;

        while (true) {
            String choice = scanner.nextLine();

            switch (choice) {
                case "1" -> status = TableStatus.AVAILABLE;
                case "2" -> status = TableStatus.OCCUPIED;
                default -> {
                    System.out.println("Ошибка: выберите 1 или 2!");
                    continue;
                }
            }
            break;
        }
        service.changeTableStatus(id, status);
        System.out.println("Статус стола успешно изменён!");
    }

    private void printTable(Table table) {
        System.out.println("ID: " + table.getId());
        System.out.println("Номер стола: " + table.getNumber());
        System.out.println("Вместимость: " + table.getCapacity());
        System.out.println("Статус: " + table.getStatus());
    }
}
