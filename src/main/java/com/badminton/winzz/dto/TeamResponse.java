package com.badminton.winzz.dto;

import java.util.List;

public class TeamResponse {

    private Long teamId;
    private String teamName;
    private int skillTotal;                 // shows how balanced the teams are
    private List<TeamPlayerResponse> players;

    public TeamResponse(){

    }

    public TeamResponse(Long teamId, String teamName, int skillTotal, List<TeamPlayerResponse> players) {
        this.teamId = teamId;
        this.teamName = teamName;
        this.skillTotal = skillTotal;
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

    public int getSkillTotal() {
        return skillTotal;
    }

    public void setSkillTotal(int skillTotal) {
        this.skillTotal = skillTotal;
    }

    public List<TeamPlayerResponse> getPlayers() {
        return players;
    }

    public void setPlayers(List<TeamPlayerResponse> players) {
        this.players = players;
    }
}
