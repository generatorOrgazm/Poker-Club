package ru.pokerclub.repository.inmemory;

import ru.pokerclub.domain.Registration;
import ru.pokerclub.repository.RegistrationRepository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryRegistrationRepository
        implements RegistrationRepository {

    private final Map<Long, Registration> registrations =
            new LinkedHashMap<>();

    private long nextId = 1;

    @Override
    public Registration save(Registration registration) {
        if (registration.getId() == null) {
            registration.setId(nextId++);
        }

        registrations.put(registration.getId(), registration);
        return registration;
    }

    @Override
    public List<Registration> findByPlayerId(Long playerId) {
        return registrations.values().stream()
                .filter(registration ->
                        registration.getPlayerId().equals(playerId))
                .toList();
    }

    @Override
    public Optional<Registration> findById(Long id) {
        return Optional.ofNullable(registrations.get(id));
    }

    @Override
    public List<Registration> findAll() {
        return new ArrayList<>(registrations.values());
    }

    @Override
    public void deleteById(Long id) {
        registrations.remove(id);
    }

    @Override
    public List<Registration> findByTournamentId(Long tournamentId) {
        return registrations.values().stream()
                .filter(registration ->
                        registration.getTournamentId().equals(tournamentId))
                .toList();
    }
}
