package com.badminton.winzz.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public class TeamEditRequest {

    @NotBlank
    @Size(max = 50)
    private String teamName;

    @NotNull               // the list must exist; it may hold fewer players while editing
    private List<Long> playerIds;


    public TeamEditRequest(String teamName, List<Long> playerIds) {
        this.teamName = teamName;
        this.playerIds = playerIds;
    }

    public String getTeamName() {
        return teamName;
    }

    public void setTeamName(String teamName) {
        this.teamName = teamName;
    }

    public List<Long> getPlayerIds() {
        return playerIds;
    }

    public void setPlayerIds(List<Long> playerIds) {
        this.playerIds = playerIds;
    }
}
