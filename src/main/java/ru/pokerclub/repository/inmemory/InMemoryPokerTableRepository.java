package ru.pokerclub.repository.inmemory;

import ru.pokerclub.domain.Table;
import ru.pokerclub.repository.PokerTableRepository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryPokerTableRepository implements PokerTableRepository {

    private final Map<Long, Table> tables = new LinkedHashMap<>();
    private long nextId = 1;

    @Override
    public Table save(Table table) {
        if (table.getId() == null) {
            table.setId(nextId++);
        }

        tables.put(table.getId(), table);
        return table;
    }

    @Override
    public Optional<Table> findById(Long id) {
        return Optional.ofNullable(tables.get(id));
    }

    @Override
    public List<Table> findAll() {
        return new ArrayList<>(tables.values());
    }

    @Override
    public void deleteById(Long id) {
        tables.remove(id);
    }
}
