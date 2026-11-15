package com.badminton.winzz.dto;

import java.util.List;

public class TeamPreviewResponse {

    private Long tournamentId;
    private String status;                  // "TEAM_PREVIEW" while the tournament is PLANNED
    private int teamCount;
    private List<TeamResponse> teams;

    public TeamPreviewResponse(){

    }

    public TeamPreviewResponse(Long tournamentId, String status, int teamCount, List<TeamResponse> teams) {
        this.tournamentId = tournamentId;
        this.status = status;
        this.teamCount = teamCount;
        this.teams = teams;
    }

    public Long getTournamentId() {
        return tournamentId;
    }

    public void setTournamentId(Long tournamentId) {
        this.tournamentId = tournamentId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getTeamCount() {
        return teamCount;
    }

    public void setTeamCount(int teamCount) {
        this.teamCount = teamCount;
    }

    public List<TeamResponse> getTeams() {
        return teams;
    }

    public void setTeams(List<TeamResponse> teams) {
        this.teams = teams;
    }
}
