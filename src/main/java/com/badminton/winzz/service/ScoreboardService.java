package com.badminton.winzz.service;

import com.badminton.winzz.dto.*;
import com.badminton.winzz.exeception.ResourceNotFoundException;
import com.badminton.winzz.models.Tournament;
import com.badminton.winzz.models.TournamentStatus;
import com.badminton.winzz.repository.TournamentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class ScoreboardService {

    @Autowired
    private TournamentRepository tournamentRepository;

    @Autowired
    private MatchService matchService;

    @Autowired
    private StandingsService standingsService;


    @Transactional(readOnly = true)
    public ScoreboardResponse getScoreboard(Long tournamentId, Long requesterId) {

        // Both calls check access and throw 404 / 403 themselves
        MatchListResponse matchList = matchService.list(tournamentId, requesterId);
        StandingsResponse standings = standingsService.getStandings(tournamentId, requesterId);

        Optional<Tournament> found = tournamentRepository.findById(tournamentId);
        if (found.isEmpty()) {
            throw new ResourceNotFoundException("Tournament not found");
        }
        Tournament tournament = found.get();

        // Group the (already ordered) matches by round
        Map<Integer, List<MatchResponse>> byRound = new LinkedHashMap<>();
        for (MatchResponse match : matchList.getMatches()) {
            if (!byRound.containsKey(match.getRoundNumber())) {
                byRound.put(match.getRoundNumber(), new ArrayList<>());
            }
            byRound.get(match.getRoundNumber()).add(match);
        }
        List<RoundResponse> rounds = new ArrayList<>();
        for (Map.Entry<Integer, List<MatchResponse>> entry : byRound.entrySet()) {
            RoundResponse round = new RoundResponse();
            round.setRoundNumber(entry.getKey());
            round.setMatches(entry.getValue());
            rounds.add(round);
        }

        // Champions: the rank 1 team(s), only when the tournament is finished
        List<String> champions = new ArrayList<>();
        if (tournament.getStatus() == TournamentStatus.COMPLETED) {
            for (TeamStandingResponse s : standings.getStandings()) {
                if (s.getRank() == 1) {
                    champions.add(s.getTeamName());
                }
            }
        }

        int total = standings.getMatchesTotal();
        int done = standings.getMatchesCompleted();

        ScoreboardResponse response = new ScoreboardResponse();
        response.setTournamentId(tournamentId);
        response.setName(tournament.getName());
        response.setVenue(tournament.getVenue());
        response.setFormat(tournament.getFormat());
        response.setStatus(tournament.getStatus());
        response.setMatchesCompleted(done);
        response.setMatchesTotal(total);
        response.setProgressPercent(total == 0 ? 0 : done * 100 / total);
        response.setRounds(rounds);
        response.setStandings(standings.getStandings());
        response.setChampions(champions);
        return response;
    }
}
