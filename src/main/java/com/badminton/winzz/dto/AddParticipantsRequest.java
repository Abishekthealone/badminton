package com.badminton.winzz.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public class AddParticipantsRequest {
    @NotEmpty
    @Size(max = 50)
    private List<Long> playerIds;

    public AddParticipantsRequest(){

    }
    public AddParticipantsRequest(List<Long> playerIds) {
        this.playerIds = playerIds;
    }

    public List<Long> getPlayerIds() {
        return playerIds;
    }

    public void setPlayerIds(List<Long> playerIds) {
        this.playerIds = playerIds;
    }
}
