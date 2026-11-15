package com.badminton.winzz.service;


import com.badminton.winzz.dto.*;
import com.badminton.winzz.exeception.BusinessRuleException;
import com.badminton.winzz.exeception.ConflictException;
import com.badminton.winzz.exeception.ForbiddenOperationException;
import com.badminton.winzz.exeception.ResourceNotFoundException;
import com.badminton.winzz.helper.BadmintonScoreValidator;
import com.badminton.winzz.helper.RoundRobinScheduler;
import com.badminton.winzz.models.*;
import com.badminton.winzz.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class MatchService {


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
    private RoundRobinScheduler roundRobinScheduler;

    @Autowired
    private MatchScoreHistoryRepository historyRepository;

    @Autowired
    private BadmintonScoreValidator scoreValidator;

    @Autowired
    private CustomerUserDetailsServiceRepository customerUserDetailsServiceRepository;


    // ---------- GENERATE ----------
    @Transactional
    public MatchListResponse generate(Long tournamentId, Long requesterId) {

        Optional<Tournament> found = tournamentRepository.findByIdForUpdate(tournamentId);
        if (found.isEmpty()) {
            throw new ResourceNotFoundException("Tournament not found");
        }
        Tournament tournament = found.get();

        if (!tournament.getOrganizer().getId().equals(requesterId)) {
            throw new ForbiddenOperationException("Only the tournament organizer can generate matches");
        }

        if (matchRepository.existsByTournamentId(tournamentId)) {
            throw new ConflictException("Matches have already been generated for this tournament");
        }

        if (tournament.getStatus() != TournamentStatus.TEAMS_CONFIRMED) {
            throw new BusinessRuleException(
                    "Matches can only be generated after teams are confirmed (status is "
                            + tournament.getStatus() + ")");
        }

        List<Team> teams = teamRepository.findByTournamentIdOrderById(tournamentId);
        if (teams.size() < 2) {
            throw new BusinessRuleException("At least 2 teams are needed to generate matches");
        }

        List<MatchPairing> pairings = roundRobinScheduler.schedule(teams);

        int matchNumber = 1;
        for (MatchPairing pairing : pairings) {
            matchRepository.save(new TournamentMatch(
                    tournament, pairing.getRoundNumber(), matchNumber,
                    pairing.getTeam1(), pairing.getTeam2()));
            matchNumber++;
        }

        return buildListResponse(tournament);
    }

    // ---------- LIST ----------
    @Transactional(readOnly = true)
    public MatchListResponse list(Long tournamentId, Long requesterId) {
        Optional<Tournament> found = tournamentRepository.findById(tournamentId);
        if (found.isEmpty()) {
            throw new ResourceNotFoundException("Tournament not found");
        }
        checkCanView(found.get(), requesterId);
        return buildListResponse(found.get());
    }

    // ---------- ONE MATCH ----------
    @Transactional(readOnly = true)
    public MatchResponse getMatch(Long matchId, Long requesterId) {
        Optional<TournamentMatch> found = matchRepository.findByIdWithTeams(matchId);
        if (found.isEmpty()) {
            throw new ResourceNotFoundException("Match not found");
        }
        TournamentMatch match = found.get();
        Tournament tournament = match.getTournament();
        checkCanView(tournament, requesterId);

        return toResponse(match, loadPlayersByTeam(tournament.getId()));
    }

    private void checkCanView(Tournament tournament, Long userId) {
        if (tournament.getOrganizer().getId().equals(userId)) {
            return;
        }
        if (participantRepository.findByTournamentIdAndPlayerId(tournament.getId(), userId).isPresent()) {
            return;
        }
        throw new ForbiddenOperationException(
                "Only the organizer or a participant can view this tournament's matches");
    }

    private Map<Long, List<TeamPlayerResponse>> loadPlayersByTeam(Long tournamentId) {
        Map<Long, List<TeamPlayerResponse>> result = new HashMap<>();
        List<TeamMember> members = teamMemberRepository.findAllWithPlayerByTournamentId(tournamentId);

        for (TeamMember member : members) {
            Long teamId = member.getTeam().getId();
            if (!result.containsKey(teamId)) {
                result.put(teamId, new ArrayList<>());
            }
            Users u = member.getPlayer();
            TeamPlayerResponse p = new TeamPlayerResponse();
            p.setPlayerId(u.getId());
            p.setUsername(u.getUsername());
            p.setSkillLevel(u.getLevel());
            result.get(teamId).add(p);
        }
        return result;
    }

    private MatchListResponse buildListResponse(Tournament tournament) {
        List<TournamentMatch> matches = matchRepository.findAllByTournamentIdWithTeams(tournament.getId());
        Map<Long, List<TeamPlayerResponse>> playersByTeam = loadPlayersByTeam(tournament.getId());

        List<MatchResponse> items = new ArrayList<>();
        int roundCount = 0;
        for (TournamentMatch match : matches) {
            items.add(toResponse(match, playersByTeam));
            if (match.getRoundNumber() > roundCount) {
                roundCount = match.getRoundNumber();
            }
        }

        MatchListResponse response = new MatchListResponse();
        response.setTournamentId(tournament.getId());
        response.setMatchCount(items.size());
        response.setRoundCount(roundCount);
        response.setMatches(items);
        return response;
    }

    private MatchResponse toResponse(TournamentMatch match, Map<Long, List<TeamPlayerResponse>> playersByTeam) {
        MatchResponse r = new MatchResponse();
        r.setMatchId(match.getId());
        r.setTournamentId(match.getTournament().getId());
        r.setRoundNumber(match.getRoundNumber());
        r.setMatchNumber(match.getMatchNumber());
        r.setTeam1(toTeamResponse(match.getTeam1(), playersByTeam));
        r.setTeam2(toTeamResponse(match.getTeam2(), playersByTeam));
        r.setScheduledTime(match.getScheduledTime());
        r.setStatus(match.getStatus());
        r.setTeam1Score(match.getTeam1Score());
        r.setTeam2Score(match.getTeam2Score());
        r.setWinnerTeamId(match.getWinner() == null ? null : match.getWinner().getId());
        return r;
    }


    private MatchTeamResponse toTeamResponse(Team team, Map<Long, List<TeamPlayerResponse>> playersByTeam) {
        MatchTeamResponse t = new MatchTeamResponse();
        t.setTeamId(team.getId());
        t.setTeamName(team.getName());
        List<TeamPlayerResponse> players = playersByTeam.get(team.getId());
        t.setPlayers(players == null ? new ArrayList<>() : players);
        return t;
    }


    // ---------- UPDATE SCORE ----------
    @Transactional
    public ScoreUpdateResponse updateScore(Long matchId, UpdateScoreRequest request, Long requesterId) {

        // 1. Which tournament does this match belong to? (read from the database, never from the client)
        Optional<Long> tournamentIdFound = matchRepository.findTournamentIdByMatchId(matchId);
        if (tournamentIdFound.isEmpty()) {
            throw new ResourceNotFoundException("Match not found");
        }
        Long tournamentId = tournamentIdFound.get();

        // 2. Lock the tournament first, so score updates for one tournament queue up
        Optional<Tournament> tournamentFound = tournamentRepository.findByIdForUpdate(tournamentId);
        if (tournamentFound.isEmpty()) {
            throw new ResourceNotFoundException("Tournament not found");
        }
        Tournament tournament = tournamentFound.get();

        checkCanScore(tournament, requesterId);

        if (tournament.getStatus() == TournamentStatus.PLANNED
                || tournament.getStatus() == TournamentStatus.CANCELLED) {
            throw new BusinessRuleException("Scores cannot be entered while the tournament is "
                    + tournament.getStatus());
        }

        // 3. Load the match (after the lock, so we see the latest data)
        Optional<TournamentMatch> matchFound = matchRepository.findByIdWithTeams(matchId);
        if (matchFound.isEmpty()) {
            throw new ResourceNotFoundException("Match not found");
        }
        TournamentMatch match = matchFound.get();

        if (match.getStatus() == MatchStatus.CANCELLED) {
            throw new BusinessRuleException("This match was cancelled and cannot be scored");
        }

        // 4. Validate the score against the badminton rules
        int score1 = request.getTeam1Score();
        int score2 = request.getTeam2Score();
        scoreValidator.validate(score1, score2);

        // 5. Same score as before? Nothing to do (protects against double clicks)
        if (match.getStatus() == MatchStatus.COMPLETED
                && request.getTeam1Score().equals(match.getTeam1Score())
                && request.getTeam2Score().equals(match.getTeam2Score())) {
            return buildScoreResponse(match, tournament);
        }

        // 6. Remember what changed (old values are null on the first score)
        MatchScoreHistory history = new MatchScoreHistory(
                match,
                match.getTeam1Score(), match.getTeam2Score(),
                score1, score2,
                customerUserDetailsServiceRepository.getReferenceById(requesterId),
                request.getReason());
        historyRepository.save(history);

        // 7. Apply the score. The SERVER decides the winner.
        match.setTeam1Score(score1);
        match.setTeam2Score(score2);
        match.setWinner(score1 > score2 ? match.getTeam1() : match.getTeam2());
        match.setStatus(MatchStatus.COMPLETED);
        matchRepository.save(match);

        // 8. Update the tournament status
        if (tournament.getStatus() == TournamentStatus.TEAMS_CONFIRMED) {
            tournament.setStatus(TournamentStatus.IN_PROGRESS);
        }
        long unfinished = matchRepository.countByTournamentIdAndStatusIn(
                tournamentId, List.of(MatchStatus.SCHEDULED, MatchStatus.IN_PROGRESS));
        if (unfinished == 0 && tournament.getStatus() == TournamentStatus.IN_PROGRESS) {
            tournament.setStatus(TournamentStatus.COMPLETED);
        }
        tournamentRepository.save(tournament);

        return buildScoreResponse(match, tournament);
    }

    // ---------- SCORE HISTORY ----------
    @Transactional(readOnly = true)
    public List<ScoreHistoryResponse> getScoreHistory(Long matchId, Long requesterId) {

        Optional<TournamentMatch> found = matchRepository.findById(matchId);
        if (found.isEmpty()) {
            throw new ResourceNotFoundException("Match not found");
        }
        checkCanScore(found.get().getTournament(), requesterId);

        List<ScoreHistoryResponse> result = new ArrayList<>();
        for (MatchScoreHistory h : historyRepository.findAllByMatchId(matchId)) {
            ScoreHistoryResponse r = new ScoreHistoryResponse();
            r.setHistoryId(h.getId());
            r.setOldTeam1Score(h.getOldTeam1Score());
            r.setOldTeam2Score(h.getOldTeam2Score());
            r.setNewTeam1Score(h.getNewTeam1Score());
            r.setNewTeam2Score(h.getNewTeam2Score());
            r.setChangedById(h.getChangedBy().getId());
            r.setChangedByUsername(h.getChangedBy().getUsername());
            r.setChangedAt(h.getChangedAt());
            r.setReason(h.getReason());
            result.add(r);
        }
        return result;
    }

// ---------- HELPERS ----------

    // Today only the organizer may enter scores. Scorekeepers can be added here later.
    private void checkCanScore(Tournament tournament, Long userId) {
        if (!tournament.getOrganizer().getId().equals(userId)) {
            throw new ForbiddenOperationException("Only the tournament organizer can enter or view score changes");
        }
    }

    private ScoreUpdateResponse buildScoreResponse(TournamentMatch match, Tournament tournament) {
        ScoreUpdateResponse response = new ScoreUpdateResponse();
        response.setMatch(toResponse(match, loadPlayersByTeam(tournament.getId())));
        response.setTournamentStatus(tournament.getStatus());
        return response;
    }
}
