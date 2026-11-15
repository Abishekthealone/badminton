package com.badminton.winzz.helper;

import com.badminton.winzz.dto.TeamStandingResponse;
import com.badminton.winzz.models.Team;
import com.badminton.winzz.models.TournamentMatch;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class StandingsCalculator {

    public static final int POINTS_PER_WIN = 2;
    public static final int POINTS_PER_LOSS = 0;

    public List<TeamStandingResponse> calculate(List<Team> teams, List<TournamentMatch> completedMatches) {

        // Every team starts at zero, so teams that haven't played still appear
        Map<Long, TeamStandingResponse> byTeam = new LinkedHashMap<>();
        for (Team team : teams) {
            TeamStandingResponse s = new TeamStandingResponse();
            s.setTeamId(team.getId());
            s.setTeamName(team.getName());
            byTeam.put(team.getId(), s);
        }

        // Add up each completed match for both teams
        for (TournamentMatch match : completedMatches) {
            int score1 = match.getTeam1Score();
            int score2 = match.getTeam2Score();
            record(byTeam.get(match.getTeam1().getId()), score1, score2);
            record(byTeam.get(match.getTeam2().getId()), score2, score1);
        }

        List<TeamStandingResponse> list = new ArrayList<>(byTeam.values());

        // Ranking rules: points, wins, point difference, points scored, then name
        list.sort((a, b) -> {
            if (a.getTournamentPoints() != b.getTournamentPoints()) {
                return b.getTournamentPoints() - a.getTournamentPoints();
            }
            if (a.getWon() != b.getWon()) {
                return b.getWon() - a.getWon();
            }
            if (a.getPointDifference() != b.getPointDifference()) {
                return b.getPointDifference() - a.getPointDifference();
            }
            if (a.getPointsScored() != b.getPointsScored()) {
                return b.getPointsScored() - a.getPointsScored();
            }
            return a.getTeamName().compareToIgnoreCase(b.getTeamName());
        });

        // Teams equal on all four rules share a rank (1, 1, 3, ...)
        for (int i = 0; i < list.size(); i++) {
            TeamStandingResponse current = list.get(i);
            if (i > 0 && sameRecord(list.get(i - 1), current)) {
                current.setRank(list.get(i - 1).getRank());
            } else {
                current.setRank(i + 1);
            }
        }
        return list;
    }

    private void record(TeamStandingResponse s, int scored, int conceded) {
        s.setPlayed(s.getPlayed() + 1);
        s.setPointsScored(s.getPointsScored() + scored);
        s.setPointsConceded(s.getPointsConceded() + conceded);
        s.setPointDifference(s.getPointDifference() + (scored - conceded));
        if (scored > conceded) {
            s.setWon(s.getWon() + 1);
            s.setTournamentPoints(s.getTournamentPoints() + POINTS_PER_WIN);
        } else {
            s.setLost(s.getLost() + 1);
            s.setTournamentPoints(s.getTournamentPoints() + POINTS_PER_LOSS);
        }
    }

    private boolean sameRecord(TeamStandingResponse a, TeamStandingResponse b) {
        return a.getTournamentPoints() == b.getTournamentPoints()
                && a.getWon() == b.getWon()
                && a.getPointDifference() == b.getPointDifference()
                && a.getPointsScored() == b.getPointsScored();
    }

}
