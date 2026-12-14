package ru.pokerclub.jdbc;

import ru.pokerclub.domain.Player;
import ru.pokerclub.repository.PlayerRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PlayerJdbcRepository implements PlayerRepository {

    private final Database database;

    public PlayerJdbcRepository(Database database) {
        this.database = database;
    }


    @Override
    public Player save(Player player) {
        String sql;

        if (player.getId() == null) {
            sql = """
                INSERT INTO players (name, age)
                VALUES (?, ?)
                RETURNING id
                """;
        } else {
            sql = """
                INSERT INTO players (id, name, age)
                VALUES (?, ?, ?)
                ON CONFLICT (id) DO UPDATE SET
                    name = EXCLUDED.name,
                    age = EXCLUDED.age
                RETURNING id
                """;
        }

        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            int index = 1;

            if (player.getId() != null) {
                statement.setLong(index++, player.getId());
            }

            statement.setString(index++, player.getName());
            statement.setInt(index, player.getAge());

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    player.setId(resultSet.getLong("id"));
                }
            }

            return player;

        } catch (SQLException e) {
            throw new IllegalStateException("Cannot save player", e);
        }
    }


    @Override
    public Optional<Player> findById(Long id) {
        String sql = "SELECT * FROM players WHERE id = ?";

        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapPlayer(resultSet));
                }
            }

            return Optional.empty();

        } catch (SQLException e) {
            throw new IllegalStateException("Cannot find player", e);
        }
    }

    @Override
    public List<Player> findAll() {
        String sql = "SELECT * FROM players ORDER BY id";
        List<Player> players = new ArrayList<>();

        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                players.add(mapPlayer(resultSet));
            }

            return players;

        } catch (SQLException e) {
            throw new IllegalStateException("Cannot get players", e);
        }
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM players WHERE id = ?";

        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, id);
            statement.executeUpdate();

        } catch (SQLException e) {
            throw new IllegalStateException("Cannot delete player", e);
        }
    }

    private Player mapPlayer(ResultSet resultSet) throws SQLException {
        Player player = new Player(
                resultSet.getString("name"),
                resultSet.getInt("age")
        );

        player.setId(resultSet.getLong("id"));

        return player;
    }
}
