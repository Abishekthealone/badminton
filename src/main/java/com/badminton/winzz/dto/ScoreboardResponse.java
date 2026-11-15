package com.badminton.winzz.dto;

import com.badminton.winzz.models.TournamentFormat;
import com.badminton.winzz.models.TournamentStatus;

import java.util.List;

public class ScoreboardResponse {

    private Long tournamentId;
    private String name;
    private String venue;
    private TournamentFormat format;
    private TournamentStatus status;
    private int matchesCompleted;
    private int matchesTotal;
    private int progressPercent;
    private List<RoundResponse> rounds;
    private List<TeamStandingResponse> standings;
    private List<String> champions;

    public ScoreboardResponse(){}

    public ScoreboardResponse(Long tournamentId, String name, String venue, TournamentFormat format, TournamentStatus status, int matchesCompleted, int matchesTotal, int progressPercent, List<RoundResponse> rounds, List<TeamStandingResponse> standings, List<String> champions) {
        this.tournamentId = tournamentId;
        this.name = name;
        this.venue = venue;
        this.format = format;
        this.status = status;
        this.matchesCompleted = matchesCompleted;
        this.matchesTotal = matchesTotal;
        this.progressPercent = progressPercent;
        this.rounds = rounds;
        this.standings = standings;
        this.champions = champions;
    }

    public Long getTournamentId() {
        return tournamentId;
    }

    public void setTournamentId(Long tournamentId) {
        this.tournamentId = tournamentId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getVenue() {
        return venue;
    }

    public void setVenue(String venue) {
        this.venue = venue;
    }

    public TournamentFormat getFormat() {
        return format;
    }

    public void setFormat(TournamentFormat format) {
        this.format = format;
    }

    public TournamentStatus getStatus() {
        return status;
    }

    public void setStatus(TournamentStatus status) {
        this.status = status;
    }

    public int getMatchesCompleted() {
        return matchesCompleted;
    }

    public void setMatchesCompleted(int matchesCompleted) {
        this.matchesCompleted = matchesCompleted;
    }

    public int getMatchesTotal() {
        return matchesTotal;
    }

    public void setMatchesTotal(int matchesTotal) {
        this.matchesTotal = matchesTotal;
    }

    public int getProgressPercent() {
        return progressPercent;
    }

    public void setProgressPercent(int progressPercent) {
        this.progressPercent = progressPercent;
    }

    public List<RoundResponse> getRounds() {
        return rounds;
    }

    public void setRounds(List<RoundResponse> rounds) {
        this.rounds = rounds;
    }

    public List<TeamStandingResponse> getStandings() {
        return standings;
    }

    public void setStandings(List<TeamStandingResponse> standings) {
        this.standings = standings;
    }

    public List<String> getChampions() {
        return champions;
    }

    public void setChampions(List<String> champions) {
        this.champions = champions;
    }
}
