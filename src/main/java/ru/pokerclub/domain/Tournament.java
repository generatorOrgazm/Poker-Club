package ru.pokerclub.domain;

import ru.pokerclub.domain.enums.TournamentStatus;

import java.time.LocalDateTime;

public class Tournament {

    private Long id;
    private String name;
    private LocalDateTime startTime;
    private int capacity;
    private TournamentStatus status;

    public Tournament(String name, LocalDateTime startTime, int capacity) {
        this.name = name;
        this.startTime = startTime;
        this.capacity = capacity;
        this.status = TournamentStatus.PLANNED;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public int getCapacity() {
        return capacity;
    }

    public TournamentStatus getStatus() {
        return status;
    }

    public void setStatus(TournamentStatus status) {
        this.status = status;
    }
}
