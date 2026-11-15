package com.badminton.winzz.dto;

import com.badminton.winzz.models.TournamentStatus;

public class ScoreUpdateResponse {

    private MatchResponse match;
    private TournamentStatus tournamentStatus;

    public ScoreUpdateResponse(MatchResponse match, TournamentStatus tournamentStatus) {
        this.match = match;
        this.tournamentStatus = tournamentStatus;
    }


    public ScoreUpdateResponse(){

    }
    public MatchResponse getMatch() {
        return match;
    }

    public void setMatch(MatchResponse match) {
        this.match = match;
    }

    public TournamentStatus getTournamentStatus() {
        return tournamentStatus;
    }

    public void setTournamentStatus(TournamentStatus tournamentStatus) {
        this.tournamentStatus = tournamentStatus;
    }
}
