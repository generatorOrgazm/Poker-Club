package ru.pokerclub.jdbc;

import ru.pokerclub.domain.Table;
import ru.pokerclub.domain.enums.TableStatus;
import ru.pokerclub.repository.PokerTableRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TableJdbcRepository implements PokerTableRepository {

    private final Database database;

    public TableJdbcRepository(Database database) {
        this.database = database;
    }


    @Override
    public Table save(Table table) {
        String sql;

        if (table.getId() == null) {
            sql = """
                INSERT INTO poker_tables (table_number, capacity, status)
                VALUES (?, ?, ?)
                RETURNING id
                """;
        } else {
            sql = """
                INSERT INTO poker_tables (id, table_number, capacity, status)
                VALUES (?, ?, ?, ?)
                ON CONFLICT (id) DO UPDATE SET
                    table_number = EXCLUDED.table_number,
                    capacity = EXCLUDED.capacity,
                    status = EXCLUDED.status
                RETURNING id
                """;
        }

        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            int index = 1;

            if (table.getId() != null) {
                statement.setLong(index++, table.getId());
            }

            statement.setInt(index++, table.getNumber());
            statement.setInt(index++, table.getCapacity());
            statement.setString(index, table.getStatus().name());

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    table.setId(resultSet.getLong("id"));
                }
            }

            return table;

        } catch (SQLException e) {
            throw new IllegalStateException("Cannot save table", e);
        }
    }


    @Override
    public Optional<Table> findById(Long id) {
        String sql = "SELECT * FROM poker_tables WHERE id = ?";

        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapTable(resultSet));
                }
            }

            return Optional.empty();

        } catch (SQLException e) {
            throw new IllegalStateException("Cannot find table", e);
        }
    }

    @Override
    public List<Table> findAll() {
        String sql = "SELECT * FROM poker_tables ORDER BY id";
        List<Table> tables = new ArrayList<>();

        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                tables.add(mapTable(resultSet));
            }

            return tables;

        } catch (SQLException e) {
            throw new IllegalStateException("Cannot get tables", e);
        }
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM poker_tables WHERE id = ?";

        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, id);
            statement.executeUpdate();

        } catch (SQLException e) {
            throw new IllegalStateException("Cannot delete table", e);
        }
    }

    private Table mapTable(ResultSet resultSet) throws SQLException {
        Table table = new Table(
                resultSet.getInt("table_number"),
                resultSet.getInt("capacity")
        );

        table.setId(resultSet.getLong("id"));
        table.setStatus(
                TableStatus.valueOf(resultSet.getString("status"))
        );

        return table;
    }
}
