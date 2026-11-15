package com.badminton.winzz.service;


import com.badminton.winzz.dto.StandingsResponse;
import com.badminton.winzz.dto.TeamStandingResponse;
import com.badminton.winzz.exeception.ForbiddenOperationException;
import com.badminton.winzz.exeception.ResourceNotFoundException;
import com.badminton.winzz.helper.StandingsCalculator;
import com.badminton.winzz.models.*;
import com.badminton.winzz.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class StandingsService {


    @Autowired
    private TournamentRepository tournamentRepository;

    @Autowired
    private TournamentParticipantRepository participantRepository;

    @Autowired
    private TeamRepository teamRepository;

    @Autowired
    private TeamMemberRepository teamMemberRepository;

    @Autowired
    private TournamentMatchRepository matchRepository;

    @Autowired
    private StandingsCalculator standingsCalculator;



    @Transactional(readOnly = true)
    public StandingsResponse getStandings(Long tournamentId, Long requesterId) {

        Optional<Tournament> found = tournamentRepository.findById(tournamentId);
        if (found.isEmpty()) {
            throw new ResourceNotFoundException("Tournament not found");
        }
        Tournament tournament = found.get();
        checkCanView(tournament, requesterId);

        List<Team> teams = teamRepository.findByTournamentIdOrderById(tournamentId);
        List<TournamentMatch> allMatches = matchRepository.findAllByTournamentIdWithTeams(tournamentId);

        // Only completed matches count
        List<TournamentMatch> completed = new ArrayList<>();
        for (TournamentMatch match : allMatches) {
            if (match.getStatus() == MatchStatus.COMPLETED) {
                completed.add(match);
            }
        }

        List<TeamStandingResponse> standings = standingsCalculator.calculate(teams, completed);

        // Attach each team's player usernames
        Map<Long, List<String>> namesByTeam = new HashMap<>();
        for (TeamMember member : teamMemberRepository.findAllWithPlayerByTournamentId(tournamentId)) {
            Long teamId = member.getTeam().getId();
            if (!namesByTeam.containsKey(teamId)) {
                namesByTeam.put(teamId, new ArrayList<>());
            }
            namesByTeam.get(teamId).add(member.getPlayer().getUsername());
        }
        for (TeamStandingResponse s : standings) {
            List<String> names = namesByTeam.get(s.getTeamId());
            s.setPlayers(names == null ? new ArrayList<>() : names);
        }

        StandingsResponse response = new StandingsResponse();
        response.setTournamentId(tournamentId);
        response.setTournamentStatus(tournament.getStatus());
        response.setMatchesCompleted(completed.size());
        response.setMatchesTotal(allMatches.size());
        response.setRankingRules(List.of(
                "Win = " + StandingsCalculator.POINTS_PER_WIN + " tournament points, loss = "
                        + StandingsCalculator.POINTS_PER_LOSS,
                "1. Most tournament points",
                "2. Most wins",
                "3. Best point difference",
                "4. Most points scored",
                "Teams equal on all four share a rank"));
        response.setStandings(standings);
        return response;
    }

    // Organizer or any participant of the tournament
    private void checkCanView(Tournament tournament, Long userId) {
        if (tournament.getOrganizer().getId().equals(userId)) {
            return;
        }
        if (participantRepository.findByTournamentIdAndPlayerId(tournament.getId(), userId).isPresent()) {
            return;
        }
        throw new ForbiddenOperationException("Only the organizer or a participant can view the standings");
    }
}
