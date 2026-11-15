package com.badminton.winzz.dto;

import com.badminton.winzz.models.TournamentStatus;

import java.util.List;

public class StandingsResponse {
    private Long tournamentId;
    private TournamentStatus tournamentStatus;
    private int matchesCompleted;
    private int matchesTotal;
    private List<String> rankingRules;
    private List<TeamStandingResponse> standings;


    public StandingsResponse(){}
    public StandingsResponse(Long tournamentId, TournamentStatus tournamentStatus, int matchesCompleted, int matchesTotal, List<String> rankingRules, List<TeamStandingResponse> standings) {
        this.tournamentId = tournamentId;
        this.tournamentStatus = tournamentStatus;
        this.matchesCompleted = matchesCompleted;
        this.matchesTotal = matchesTotal;
        this.rankingRules = rankingRules;
        this.standings = standings;
    }

    public Long getTournamentId() {
        return tournamentId;
    }

    public void setTournamentId(Long tournamentId) {
        this.tournamentId = tournamentId;
    }

    public TournamentStatus getTournamentStatus() {
        return tournamentStatus;
    }

    public void setTournamentStatus(TournamentStatus tournamentStatus) {
        this.tournamentStatus = tournamentStatus;
    }

    public int getMatchesCompleted() {
        return matchesCompleted;
    }

    public void setMatchesCompleted(int matchesCompleted) {
        this.matchesCompleted = matchesCompleted;
    }

    public int getMatchesTotal() {
        return matchesTotal;
    }

    public void setMatchesTotal(int matchesTotal) {
        this.matchesTotal = matchesTotal;
    }

    public List<String> getRankingRules() {
        return rankingRules;
    }

    public void setRankingRules(List<String> rankingRules) {
        this.rankingRules = rankingRules;
    }

    public List<TeamStandingResponse> getStandings() {
        return standings;
    }

    public void setStandings(List<TeamStandingResponse> standings) {
        this.standings = standings;
    }
}
