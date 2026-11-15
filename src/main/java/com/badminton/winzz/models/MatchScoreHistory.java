package com.badminton.winzz.models;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(name = "match_score_history",
        indexes = @Index(name = "idx_score_history_match", columnList = "match_id"))
public class MatchScoreHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "match_id", nullable = false)
    private TournamentMatch match;

    @Column(name = "old_team1_score")        // null on the very first score
    private Integer oldTeam1Score;

    @Column(name = "old_team2_score")
    private Integer oldTeam2Score;

    @Column(name = "new_team1_score", nullable = false)
    private Integer newTeam1Score;

    @Column(name = "new_team2_score", nullable = false)
    private Integer newTeam2Score;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "changed_by", nullable = false)
    private Users changedBy;

    @Column(length = 200)
    private String reason;

    @CreationTimestamp
    @Column(name = "changed_at", updatable = false)
    private Instant changedAt;

    public MatchScoreHistory() {
    }

    public MatchScoreHistory(TournamentMatch match, Integer oldTeam1Score, Integer oldTeam2Score,
                             Integer newTeam1Score, Integer newTeam2Score,
                             Users changedBy, String reason) {
        this.match = match;
        this.oldTeam1Score = oldTeam1Score;
        this.oldTeam2Score = oldTeam2Score;
        this.newTeam1Score = newTeam1Score;
        this.newTeam2Score = newTeam2Score;
        this.changedBy = changedBy;
        this.reason = reason;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public TournamentMatch getMatch() {
        return match;
    }

    public void setMatch(TournamentMatch match) {
        this.match = match;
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

    public Users getChangedBy() {
        return changedBy;
    }

    public void setChangedBy(Users changedBy) {
        this.changedBy = changedBy;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public Instant getChangedAt() {
        return changedAt;
    }

    public void setChangedAt(Instant changedAt) {
        this.changedAt = changedAt;
    }
}
