package ru.pokerclub.repository;

import ru.pokerclub.domain.Registration;

import java.util.List;
import java.util.Optional;

public interface RegistrationRepository {

    Registration save(Registration registration);

    Optional<Registration> findById(Long id);

    List<Registration> findAll();

    List<Registration> findByPlayerId(Long playerId);

    void deleteById(Long id);

    List<Registration> findByTournamentId(Long tournamentId);
}
