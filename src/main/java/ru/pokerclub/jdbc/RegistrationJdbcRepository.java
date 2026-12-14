package ru.pokerclub.jdbc;

import ru.pokerclub.domain.Registration;
import ru.pokerclub.repository.RegistrationRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RegistrationJdbcRepository implements RegistrationRepository {

    private final Database database;

    public RegistrationJdbcRepository(Database database) {
        this.database = database;
    }


    @Override
    public Registration save(Registration registration) {
        String sql;

        if (registration.getId() == null) {
            sql = """
                INSERT INTO registrations (player_id, tournament_id, registered_at)
                VALUES (?, ?, ?)
                RETURNING id
                """;
        } else {
            sql = """
                INSERT INTO registrations (id, player_id, tournament_id, registered_at)
                VALUES (?, ?, ?, ?)
                ON CONFLICT (id) DO UPDATE SET
                    player_id = EXCLUDED.player_id,
                    tournament_id = EXCLUDED.tournament_id,
                    registered_at = EXCLUDED.registered_at
                RETURNING id
                """;
        }

        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            int index = 1;

            if (registration.getId() != null) {
                statement.setLong(index++, registration.getId());
            }

            statement.setLong(index++, registration.getPlayerId());
            statement.setLong(index++, registration.getTournamentId());
            statement.setTimestamp(
                    index,
                    Timestamp.valueOf(registration.getRegisteredAt())
            );

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    registration.setId(resultSet.getLong("id"));
                }
            }

            return registration;

        } catch (SQLException e) {
            throw new IllegalStateException("Cannot save registration", e);
        }
    }


    @Override
    public Optional<Registration> findById(Long id) {
        String sql = "SELECT * FROM registrations WHERE id = ?";

        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapRegistration(resultSet));
                }
            }

            return Optional.empty();

        } catch (SQLException e) {
            throw new IllegalStateException("Cannot find registration", e);
        }
    }

    @Override
    public List<Registration> findAll() {
        String sql = "SELECT * FROM registrations ORDER BY id";
        List<Registration> registrations = new ArrayList<>();

        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                registrations.add(mapRegistration(resultSet));
            }

            return registrations;

        } catch (SQLException e) {
            throw new IllegalStateException("Cannot get registrations", e);
        }
    }

    @Override
    public List<Registration> findByPlayerId(Long playerId) {
        String sql = "SELECT * FROM registrations WHERE player_id = ? ORDER BY id";
        List<Registration> registrations = new ArrayList<>();

        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, playerId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    registrations.add(mapRegistration(resultSet));
                }
            }

            return registrations;

        } catch (SQLException e) {
            throw new IllegalStateException("Cannot find registrations by player", e);
        }
    }

    @Override
    public List<Registration> findByTournamentId(Long tournamentId) {
        String sql = "SELECT * FROM registrations WHERE tournament_id = ? ORDER BY id";
        List<Registration> registrations = new ArrayList<>();

        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, tournamentId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    registrations.add(mapRegistration(resultSet));
                }
            }

            return registrations;

        } catch (SQLException e) {
            throw new IllegalStateException("Cannot find registrations by tournament", e);
        }
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM registrations WHERE id = ?";

        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, id);
            statement.executeUpdate();

        } catch (SQLException e) {
            throw new IllegalStateException("Cannot delete registration", e);
        }
    }

    private Registration mapRegistration(ResultSet resultSet) throws SQLException {
        Registration registration = new Registration(
                resultSet.getLong("player_id"),
                resultSet.getLong("tournament_id"),
                resultSet.getTimestamp("registered_at").toLocalDateTime()
        );
        registration.setId(resultSet.getLong("id"));
        return registration;
    }

}
