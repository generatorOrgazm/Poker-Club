package ru.pokerclub.domain;

import java.time.LocalDateTime;

public class Registration {

    private Long id;
    private Long playerId;
    private Long tournamentId;
    private LocalDateTime registeredAt;

    public Registration(Long playerId, Long tournamentId) {
        this.playerId = playerId;
        this.tournamentId = tournamentId;
        this.registeredAt = LocalDateTime.now();
    }

    public Registration(Long playerId, Long tournamentId, LocalDateTime registeredAt) {
        this.playerId = playerId;
        this.tournamentId = tournamentId;
        this.registeredAt = registeredAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getPlayerId() {
        return playerId;
    }

    public Long getTournamentId() {
        return tournamentId;
    }

    public LocalDateTime getRegisteredAt() {
        return registeredAt;
    }
}
