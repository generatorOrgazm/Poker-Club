package ru.pokerclub.repository;

import ru.pokerclub.domain.Tournament;

import java.util.List;
import java.util.Optional;

public interface TournamentRepository {

    Tournament save(Tournament tournament);

    Optional<Tournament> findById(Long id);

    List<Tournament> findAll();

    void deleteById(Long id);
}
