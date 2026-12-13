package ru.pokerclub.repository.inmemory;

import ru.pokerclub.domain.Player;
import ru.pokerclub.repository.PlayerRepository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryPlayerRepository implements PlayerRepository {

    private final Map<Long, Player> players = new LinkedHashMap<>();
    private long nextId = 1;

    @Override
    public Player save(Player player) {
        if (player.getId() == null) {
            player.setId(nextId++);
        }

        players.put(player.getId(), player);
        return player;
    }

    @Override
    public Optional<Player> findById(Long id) {
        return Optional.ofNullable(players.get(id));
    }

    @Override
    public List<Player> findAll() {
        return new ArrayList<>(players.values());
    }

    @Override
    public void deleteById(Long id) {
        players.remove(id);
    }
}
