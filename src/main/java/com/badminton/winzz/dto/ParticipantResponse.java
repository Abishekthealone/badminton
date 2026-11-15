package com.badminton.winzz.dto;

import com.badminton.winzz.models.ParticipantStatus;

import java.time.Instant;

public class ParticipantResponse {


    private Long playerId;
    private String username;
    private String firstName;
    private String lastName;
    private String level;
    private ParticipantStatus status;
    private Instant addedAt;

    public ParticipantResponse(Long playerId, String username, String firstName, String lastName, String level, ParticipantStatus status, Instant addedAt) {
        this.playerId = playerId;
        this.username = username;
        this.firstName = firstName;
        this.lastName = lastName;
        this.level = level;
        this.status = status;
        this.addedAt = addedAt;
    }

    public ParticipantResponse() {

    }

    public Long getPlayerId() {
        return playerId;
    }

    public void setPlayerId(Long playerId) {
        this.playerId = playerId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public ParticipantStatus getStatus() {
        return status;
    }

    public void setStatus(ParticipantStatus status) {
        this.status = status;
    }

    public Instant getAddedAt() {
        return addedAt;
    }

    public void setAddedAt(Instant addedAt) {
        this.addedAt = addedAt;
    }
}
