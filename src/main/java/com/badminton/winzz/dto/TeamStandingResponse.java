package com.badminton.winzz.dto;

import java.util.List;

public class TeamStandingResponse {

    private int rank;
    private Long teamId;
    private String teamName;
    private List<String> players;          // usernames, filled by the service
    private int played;
    private int won;
    private int lost;
    private int pointsScored;
    private int pointsConceded;
    private int pointDifference;
    private int tournamentPoints;

    public TeamStandingResponse(){

    }


    public TeamStandingResponse(int rank, Long teamId, String teamName, List<String> players, int played, int won, int lost, int pointsScored, int pointsConceded, int pointDifference, int tournamentPoints) {
        this.rank = rank;
        this.teamId = teamId;
        this.teamName = teamName;
        this.players = players;
        this.played = played;
        this.won = won;
        this.lost = lost;
        this.pointsScored = pointsScored;
        this.pointsConceded = pointsConceded;
        this.pointDifference = pointDifference;
        this.tournamentPoints = tournamentPoints;
    }

    public int getRank() {
        return rank;
    }

    public void setRank(int rank) {
        this.rank = rank;
    }

    public Long getTeamId() {
        return teamId;
    }

    public void setTeamId(Long teamId) {
        this.teamId = teamId;
    }

    public String getTeamName() {
        return teamName;
    }

    public void setTeamName(String teamName) {
        this.teamName = teamName;
    }

    public List<String> getPlayers() {
        return players;
    }

    public void setPlayers(List<String> players) {
        this.players = players;
    }

    public int getPlayed() {
        return played;
    }

    public void setPlayed(int played) {
        this.played = played;
    }

    public int getWon() {
        return won;
    }

    public void setWon(int won) {
        this.won = won;
    }

    public int getLost() {
        return lost;
    }

    public void setLost(int lost) {
        this.lost = lost;
    }

    public int getPointsScored() {
        return pointsScored;
    }

    public void setPointsScored(int pointsScored) {
        this.pointsScored = pointsScored;
    }

    public int getPointsConceded() {
        return pointsConceded;
    }

    public void setPointsConceded(int pointsConceded) {
        this.pointsConceded = pointsConceded;
    }

    public int getPointDifference() {
        return pointDifference;
    }

    public void setPointDifference(int pointDifference) {
        this.pointDifference = pointDifference;
    }

    public int getTournamentPoints() {
        return tournamentPoints;
    }

    public void setTournamentPoints(int tournamentPoints) {
        this.tournamentPoints = tournamentPoints;
    }
}
