package com.badminton.winzz.dto;

import java.util.List;

public class MatchListResponse {

    private Long tournamentId;
    private int matchCount;
    private int roundCount;
    private List<MatchResponse> matches;

    public MatchListResponse(){

    }

    public MatchListResponse(Long tournamentId, int matchCount, int roundCount, List<MatchResponse> matches) {
        this.tournamentId = tournamentId;
        this.matchCount = matchCount;
        this.roundCount = roundCount;
        this.matches = matches;
    }

    public Long getTournamentId() {
        return tournamentId;
    }

    public void setTournamentId(Long tournamentId) {
        this.tournamentId = tournamentId;
    }

    public int getMatchCount() {
        return matchCount;
    }

    public void setMatchCount(int matchCount) {
        this.matchCount = matchCount;
    }

    public int getRoundCount() {
        return roundCount;
    }

    public void setRoundCount(int roundCount) {
        this.roundCount = roundCount;
    }

    public List<MatchResponse> getMatches() {
        return matches;
    }

    public void setMatches(List<MatchResponse> matches) {
        this.matches = matches;
    }
}
