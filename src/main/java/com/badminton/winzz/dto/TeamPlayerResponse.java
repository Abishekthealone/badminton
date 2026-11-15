package com.badminton.winzz.dto;

public class TeamPlayerResponse {

    private Long playerId;
    private String username;
    private String skillLevel;

    public TeamPlayerResponse(){

    }

    public TeamPlayerResponse(Long playerId, String username, String skillLevel) {
        this.playerId = playerId;
        this.username = username;
        this.skillLevel = skillLevel;
    }

    public Long getPlayerId() {
        return playerId;
    }

    public void setPlayerId(Long playerId) {
        this.playerId = playerId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getSkillLevel() {
        return skillLevel;
    }

    public void setSkillLevel(String skillLevel) {
        this.skillLevel = skillLevel;
    }
}
