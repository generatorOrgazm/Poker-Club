package ru.pokerclub.repository;

import ru.pokerclub.domain.Table;

import java.util.List;
import java.util.Optional;

public interface PokerTableRepository {

    Table save(Table table);

    Optional<Table> findById(Long id);

    List<Table> findAll();

    void deleteById(Long id);
}
