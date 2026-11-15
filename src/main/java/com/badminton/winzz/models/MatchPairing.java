package com.badminton.winzz.models;

public class MatchPairing {

    private final int roundNumber;
    private final Team team1;
    private final Team team2;

    public MatchPairing(int roundNumber, Team team1, Team team2) {
        this.roundNumber = roundNumber;
        this.team1 = team1;
        this.team2 = team2;
    }

    public int getRoundNumber() { return roundNumber; }
    public Team getTeam1() { return team1; }
    public Team getTeam2() { return team2; }
}
