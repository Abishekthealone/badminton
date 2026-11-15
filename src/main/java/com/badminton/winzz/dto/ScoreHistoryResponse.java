package com.badminton.winzz.dto;

import java.time.Instant;

public class ScoreHistoryResponse {

    private Long historyId;
    private Integer oldTeam1Score;
    private Integer oldTeam2Score;
    private Integer newTeam1Score;
    private Integer newTeam2Score;
    private Long changedById;
    private String changedByUsername;
    private Instant changedAt;
    private String reason;

    public ScoreHistoryResponse(){
        
    }
    public ScoreHistoryResponse(Long historyId, Integer oldTeam1Score, Integer oldTeam2Score, Integer newTeam1Score, Integer newTeam2Score, Long changedById, String changedByUsername, Instant changedAt, String reason) {
        this.historyId = historyId;
        this.oldTeam1Score = oldTeam1Score;
        this.oldTeam2Score = oldTeam2Score;
        this.newTeam1Score = newTeam1Score;
        this.newTeam2Score = newTeam2Score;
        this.changedById = changedById;
        this.changedByUsername = changedByUsername;
        this.changedAt = changedAt;
        this.reason = reason;
    }

    public Long getHistoryId() {
        return historyId;
    }

    public void setHistoryId(Long historyId) {
        this.historyId = historyId;
    }

    public Integer getOldTeam1Score() {
        return oldTeam1Score;
    }

    public void setOldTeam1Score(Integer oldTeam1Score) {
        this.oldTeam1Score = oldTeam1Score;
    }

    public Integer getOldTeam2Score() {
        return oldTeam2Score;
    }

    public void setOldTeam2Score(Integer oldTeam2Score) {
        this.oldTeam2Score = oldTeam2Score;
    }

    public Integer getNewTeam1Score() {
        return newTeam1Score;
    }

    public void setNewTeam1Score(Integer newTeam1Score) {
        this.newTeam1Score = newTeam1Score;
    }

    public Integer getNewTeam2Score() {
        return newTeam2Score;
    }

    public void setNewTeam2Score(Integer newTeam2Score) {
        this.newTeam2Score = newTeam2Score;
    }

    public Long getChangedById() {
        return changedById;
    }

    public void setChangedById(Long changedById) {
        this.changedById = changedById;
    }

    public String getChangedByUsername() {
        return changedByUsername;
    }

    public void setChangedByUsername(String changedByUsername) {
        this.changedByUsername = changedByUsername;
    }

    public Instant getChangedAt() {
        return changedAt;
    }

    public void setChangedAt(Instant changedAt) {
        this.changedAt = changedAt;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
