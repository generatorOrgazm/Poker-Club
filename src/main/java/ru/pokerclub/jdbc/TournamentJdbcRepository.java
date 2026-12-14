package ru.pokerclub.jdbc;

import ru.pokerclub.domain.Tournament;
import ru.pokerclub.domain.enums.TournamentStatus;
import ru.pokerclub.repository.TournamentRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TournamentJdbcRepository implements TournamentRepository {

    private final Database database;

    public TournamentJdbcRepository(Database database) {
        this.database = database;
    }


    @Override
    public Tournament save(Tournament tournament) {
        String sql = """
            INSERT INTO tournaments (name, start_time, capacity, status)
            VALUES (?, ?, ?, ?)
            ON CONFLICT (id) DO UPDATE SET
                name = EXCLUDED.name,
                start_time = EXCLUDED.start_time,
                capacity = EXCLUDED.capacity,
                status = EXCLUDED.status
            RETURNING id
            """;

        try (Connection connection = database.getConnection()) {

            if (tournament.getId() == null) {
                sql = """
                    INSERT INTO tournaments (name, start_time, capacity, status)
                    VALUES (?, ?, ?, ?)
                    RETURNING id
                    """;
            } else {
                sql = """
                    INSERT INTO tournaments (id, name, start_time, capacity, status)
                    VALUES (?, ?, ?, ?, ?)
                    ON CONFLICT (id) DO UPDATE SET
                        name = EXCLUDED.name,
                        start_time = EXCLUDED.start_time,
                        capacity = EXCLUDED.capacity,
                        status = EXCLUDED.status
                    RETURNING id
                    """;
            }

            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                int index = 1;

                if (tournament.getId() != null) {
                    statement.setLong(index++, tournament.getId());
                }

                statement.setString(index++, tournament.getName());
                statement.setTimestamp(
                        index++,
                        Timestamp.valueOf(tournament.getStartTime())
                );
                statement.setInt(index++, tournament.getCapacity());
                statement.setString(index, tournament.getStatus().name());

                try (ResultSet resultSet = statement.executeQuery()) {
                    if (resultSet.next()) {
                        tournament.setId(resultSet.getLong("id"));
                    }
                }

                return tournament;
            }

        } catch (SQLException e) {
            throw new IllegalStateException("Cannot save tournament", e);
        }
    }


    @Override
    public Optional<Tournament> findById(Long id) {
        String sql = "SELECT * FROM tournaments WHERE id = ?";

        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapTournament(resultSet));
                }
            }

            return Optional.empty();

        } catch (SQLException e) {
            throw new IllegalStateException("Cannot find tournament", e);
        }
    }

    @Override
    public List<Tournament> findAll() {
        String sql = "SELECT * FROM tournaments ORDER BY id";
        List<Tournament> tournaments = new ArrayList<>();

        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                tournaments.add(mapTournament(resultSet));
            }

            return tournaments;

        } catch (SQLException e) {
            throw new IllegalStateException("Cannot get tournaments", e);
        }
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM tournaments WHERE id = ?";

        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, id);
            statement.executeUpdate();

        } catch (SQLException e) {
            throw new IllegalStateException("Cannot delete tournament", e);
        }
    }

    private Tournament mapTournament(ResultSet resultSet) throws SQLException {
        Tournament tournament = new Tournament(
                resultSet.getString("name"),
                resultSet.getTimestamp("start_time").toLocalDateTime(),
                resultSet.getInt("capacity")
        );

        tournament.setId(resultSet.getLong("id"));
        tournament.setStatus(
                TournamentStatus.valueOf(resultSet.getString("status"))
        );

        return tournament;
    }
}
