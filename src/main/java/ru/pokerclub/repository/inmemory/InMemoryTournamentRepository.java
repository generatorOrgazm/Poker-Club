package ru.pokerclub.repository.inmemory;

import ru.pokerclub.domain.Tournament;
import ru.pokerclub.repository.TournamentRepository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryTournamentRepository implements TournamentRepository {

    private final Map<Long, Tournament> tournaments = new LinkedHashMap<>();
    private long nextId = 1;

    @Override
    public Tournament save(Tournament tournament) {
        if (tournament.getId() == null) {
            tournament.setId(nextId++);
        }

        tournaments.put(tournament.getId(), tournament);
        return tournament;
    }

    @Override
    public Optional<Tournament> findById(Long id) {
        return Optional.ofNullable(tournaments.get(id));
    }

    @Override
    public List<Tournament> findAll() {
        return new ArrayList<>(tournaments.values());
    }

    @Override
    public void deleteById(Long id) {
        tournaments.remove(id);
    }
}
