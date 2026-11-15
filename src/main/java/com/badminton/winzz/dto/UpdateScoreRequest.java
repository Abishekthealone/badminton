package com.badminton.winzz.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class UpdateScoreRequest {

    @NotNull
    @Min(0)
    @Max(30)
    private Integer team1Score;

    @NotNull
    @Min(0)
    @Max(30)
    private Integer team2Score;

    @Size(max = 200)
    private String reason;

    public UpdateScoreRequest(){

    }

    public UpdateScoreRequest(Integer team1Score, Integer team2Score, String reason) {
        this.team1Score = team1Score;
        this.team2Score = team2Score;
        this.reason = reason;
    }

    public Integer getTeam1Score() {
        return team1Score;
    }

    public void setTeam1Score(Integer team1Score) {
        this.team1Score = team1Score;
    }

    public Integer getTeam2Score() {
        return team2Score;
    }

    public void setTeam2Score(Integer team2Score) {
        this.team2Score = team2Score;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
