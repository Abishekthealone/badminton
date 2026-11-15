package com.badminton.winzz.dto;

import com.badminton.winzz.models.MatchStatus;

import java.time.LocalDateTime;

public class MatchResponse {

    private Long matchId;
    private Long tournamentId;
    private int roundNumber;
    private int matchNumber;
    private MatchTeamResponse team1;
    private MatchTeamResponse team2;
    private LocalDateTime scheduledTime;
    private MatchStatus status;
    private Integer team1Score;
    private Integer team2Score;
    private Long winnerTeamId;

    public MatchResponse(){

    }

    public MatchResponse(Long matchId, Long tournamentId, int roundNumber, int matchNumber, MatchTeamResponse team1, MatchTeamResponse team2, LocalDateTime scheduledTime, MatchStatus status, Integer team1Score, Integer team2Score, Long winnerTeamId) {
        this.matchId = matchId;
        this.tournamentId = tournamentId;
        this.roundNumber = roundNumber;
        this.matchNumber = matchNumber;
        this.team1 = team1;
        this.team2 = team2;
        this.scheduledTime = scheduledTime;
        this.status = status;
        this.team1Score = team1Score;
        this.team2Score = team2Score;
        this.winnerTeamId = winnerTeamId;
    }

    public Long getMatchId() {
        return matchId;
    }

    public void setMatchId(Long matchId) {
        this.matchId = matchId;
    }

    public Long getTournamentId() {
        return tournamentId;
    }

    public void setTournamentId(Long tournamentId) {
        this.tournamentId = tournamentId;
    }

    public int getRoundNumber() {
        return roundNumber;
    }

    public void setRoundNumber(int roundNumber) {
        this.roundNumber = roundNumber;
    }

    public int getMatchNumber() {
        return matchNumber;
    }

    public void setMatchNumber(int matchNumber) {
        this.matchNumber = matchNumber;
    }

    public MatchTeamResponse getTeam1() {
        return team1;
    }

    public void setTeam1(MatchTeamResponse team1) {
        this.team1 = team1;
    }

    public MatchTeamResponse getTeam2() {
        return team2;
    }

    public void setTeam2(MatchTeamResponse team2) {
        this.team2 = team2;
    }

    public LocalDateTime getScheduledTime() {
        return scheduledTime;
    }

    public void setScheduledTime(LocalDateTime scheduledTime) {
        this.scheduledTime = scheduledTime;
    }

    public MatchStatus getStatus() {
        return status;
    }

    public void setStatus(MatchStatus status) {
        this.status = status;
    }

    public Integer getTeam1Score() {
        return team1Score;
    }

    public void setTeam1Score(Integer team1Score) {
        this.team1Score = team1Score;
    }

    public Integer getTeam2Score() {
        return team2Score;
    }

    public void setTeam2Score(Integer team2Score) {
        this.team2Score = team2Score;
    }

    public Long getWinnerTeamId() {
        return winnerTeamId;
    }

    public void setWinnerTeamId(Long winnerTeamId) {
        this.winnerTeamId = winnerTeamId;
    }
}

