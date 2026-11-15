package com.badminton.winzz.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public class UpdateTeamsRequest {

    @NotEmpty              // at least one team
    @Size(max = 64)        // sanity limit
    @Valid                 // also check the rules inside each TeamEditRequest
    private List<TeamEditRequest> teams;

    public UpdateTeamsRequest(){

    }

    public UpdateTeamsRequest(List<TeamEditRequest> teams) {
        this.teams = teams;
    }

    public List<TeamEditRequest> getTeams() {
        return teams;
    }

    public void setTeams(List<TeamEditRequest> teams) {
        this.teams = teams;
    }
}
