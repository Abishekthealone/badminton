package com.badminton.winzz.dto;

import java.util.List;

public class MatchTeamResponse {

    private Long teamId;
    private String teamName;
    private List<TeamPlayerResponse> players;

    public MatchTeamResponse(){

    }

    public MatchTeamResponse(Long teamId, String teamName, List<TeamPlayerResponse> players) {
        this.teamId = teamId;
        this.teamName = teamName;
        this.players = players;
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

    public List<TeamPlayerResponse> getPlayers() {
        return players;
    }

    public void setPlayers(List<TeamPlayerResponse> players) {
        this.players = players;
    }
}
