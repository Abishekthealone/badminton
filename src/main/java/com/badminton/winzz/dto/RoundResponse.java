package com.badminton.winzz.dto;

import java.util.List;

public class RoundResponse {

    private int roundNumber;
    private List<MatchResponse> matches;

    public RoundResponse(){}

    public RoundResponse(int roundNumber, List<MatchResponse> matches) {
        this.roundNumber = roundNumber;
        this.matches = matches;
    }

    public int getRoundNumber() {
        return roundNumber;
    }

    public void setRoundNumber(int roundNumber) {
        this.roundNumber = roundNumber;
    }

    public List<MatchResponse> getMatches() {
        return matches;
    }

    public void setMatches(List<MatchResponse> matches) {
        this.matches = matches;
    }
}
