package ru.pokerclub.service;

import ru.pokerclub.repository.PlayerRepository;
import ru.pokerclub.repository.TournamentRepository;
import ru.pokerclub.repository.PokerTableRepository;
import ru.pokerclub.repository.RegistrationRepository;
import ru.pokerclub.domain.Player;
import java.util.List;
import ru.pokerclub.domain.Tournament;
import ru.pokerclub.domain.enums.TournamentStatus;
import java.time.LocalDateTime;
import ru.pokerclub.domain.Table;
import ru.pokerclub.domain.enums.TableStatus;
import ru.pokerclub.domain.Registration;


public class PokerClubService {

    private final PlayerRepository playerRepository;
    private final TournamentRepository tournamentRepository;
    private final PokerTableRepository pokerTableRepository;
    private final RegistrationRepository registrationRepository;

    public PokerClubService(
            PlayerRepository playerRepository,
            TournamentRepository tournamentRepository,
            PokerTableRepository pokerTableRepository,
            RegistrationRepository registrationRepository) {

        this.playerRepository = playerRepository;
        this.tournamentRepository = tournamentRepository;
        this.pokerTableRepository = pokerTableRepository;
        this.registrationRepository = registrationRepository;
    }


    public Player addPlayer(String name, int age) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Имя не должно быть пустым");
        }

        for (char character : name.toCharArray()) {
            if (!Character.isLetter(character)
                    && character != ' '
                    && character != '-') {
                throw new IllegalArgumentException(
                        "Имя не должно содержать цифры или спец символы"
                );
            }
        }

        if (age < 18) {
            throw new IllegalArgumentException(
                    "Игрок должен быть не младше 18 лет"
            );
        }

        Player player = new Player(name, age);
        return playerRepository.save(player);
    }

    public List<Player> getAllPlayers() {
        return playerRepository.findAll();
    }

    public Player getPlayerById(Long id) {
        return playerRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Игрок не найден"));
    }

    public void deletePlayer(Long id) {
        getPlayerById(id);
        if (!registrationRepository.findByPlayerId(id).isEmpty()) {
            throw new IllegalArgumentException(
                    "Нельзя удалить игрока, который зарегистрирован на турниры"
            );
        }
        playerRepository.deleteById(id);
    }


    public Tournament createTournament(
            String name,
            LocalDateTime startTime,
            int capacity) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Название турнира не должно быть пустым");
        }

        if (startTime == null) {
            throw new IllegalArgumentException("Необходимо указать дату");
        }

        if (capacity < 4) {
            throw new IllegalArgumentException("Количество мест должно быть больше 4");
        }

        Tournament tournament = new Tournament(name, startTime, capacity);
        return tournamentRepository.save(tournament);
    }

    public List<Tournament> getAllTournaments() {
        return tournamentRepository.findAll();
    }

    public Tournament getTournamentById(Long id) {
        return tournamentRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Турнир не найден"));
    }

    public void changeTournamentStatus(Long id, TournamentStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Статус не должен быть пустым");
        }

        Tournament tournament = getTournamentById(id);
        tournament.setStatus(status);
        tournamentRepository.save(tournament);
    }


    public Table addPokerTable(int number, int capacity) {
        if (number <= 0 || number > 10) {
            throw new IllegalArgumentException("Неверный номер стола");
        }

        if (capacity < 4) {
            throw new IllegalArgumentException("Вместимость должна быть не менее 4 игроков");
        }

        Table table = new Table(number, capacity);
        return pokerTableRepository.save(table);
    }

    public List<Table> getAllPokerTables() {
        return pokerTableRepository.findAll();
    }

    public void changeTableStatus(Long id, TableStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Статус не должен быть пустым");
        }

        Table table = pokerTableRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Стол не найден"));

        table.setStatus(status);
        pokerTableRepository.save(table);
    }


    public Registration registerPlayer(Long playerId, Long tournamentId) {

        getPlayerById(playerId);

        Tournament tournament = getTournamentById(tournamentId);

        if (tournament.getStatus() == TournamentStatus.CANCELLED) {
            throw new IllegalArgumentException("Турнир отменён =(");
        }

        List<Registration> registrations =
                registrationRepository.findByTournamentId(tournamentId);

        for (Registration registration : registrations) {
            if (registration.getPlayerId().equals(playerId)) {
                throw new IllegalArgumentException(
                        "Игрок уже зарегистрирован");
            }
        }

        if (registrations.size() >= tournament.getCapacity()) {
            throw new IllegalArgumentException(
                    "На турнир нет мест =(");
        }

        Registration registration =
                new Registration(playerId, tournamentId);

        return registrationRepository.save(registration);
    }

    public List<Registration> getTournamentRegistrations(Long tournamentId) {
        getTournamentById(tournamentId);

        return registrationRepository.findByTournamentId(tournamentId);
    }

    public void cancelRegistration(Long registrationId) {
        registrationRepository.findById(registrationId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Регистрация не найдена"));

        registrationRepository.deleteById(registrationId);
    }
}