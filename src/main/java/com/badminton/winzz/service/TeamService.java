package com.badminton.winzz.service;
import com.badminton.winzz.dto.*;
import com.badminton.winzz.exeception.BusinessRuleException;
import com.badminton.winzz.exeception.ForbiddenOperationException;
import com.badminton.winzz.exeception.ResourceNotFoundException;
import com.badminton.winzz.helper.SkillLevels;
import com.badminton.winzz.helper.TeamGenerationStrategy;
import com.badminton.winzz.models.*;
import com.badminton.winzz.repository.TeamMemberRepository;
import com.badminton.winzz.repository.TeamRepository;
import com.badminton.winzz.repository.TournamentParticipantRepository;
import com.badminton.winzz.repository.TournamentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;



import java.util.*;

@Service
public class TeamService {

    @Autowired
    private TournamentRepository tournamentRepository;

    @Autowired
    private TournamentParticipantRepository participantRepository;

    @Autowired
    private TeamRepository teamRepository;

    @Autowired
    private TeamMemberRepository teamMemberRepository;

    @Autowired
    private TeamGenerationStrategy teamGenerationStrategy;


    @Transactional
    public TeamPreviewResponse generate(Long tournamentId, Long requesterId) {

        Tournament tournament = getTournamentForUpdate(tournamentId);
        checkOrganizer(tournament, requesterId);
        checkTeamsEditable(tournament);

        // Eligible players = confirmed participants
        List<TournamentParticipant> rows = participantRepository.findAllWithPlayer(tournamentId);
        List<Users> players = new ArrayList<>();
        for (TournamentParticipant row : rows) {
            if (row.getStatus() == ParticipantStatus.CONFIRMED) {
                players.add(row.getPlayer());
            }
        }

        checkPlayerCount(tournament.getFormat(), players.size());

        // Throw away the previous preview (members first, because they point to teams)
        teamMemberRepository.deleteAllByTournamentId(tournamentId);
        teamRepository.deleteAllByTournamentId(tournamentId);

        // Ask the strategy to make the groups, then save them
        List<List<Users>> groups = teamGenerationStrategy.generateTeams(players, tournament.getFormat());

        int number = 1;
        for (List<Users> group : groups) {
            Team team = new Team(tournament, "Team " + number);
            teamRepository.save(team);
            for (Users player : group) {
                teamMemberRepository.save(new TeamMember(tournament, team, player));
            }
            number++;
        }

        return buildResponse(tournament);
    }

    // ---------- VIEW CURRENT TEAMS ----------
    @Transactional(readOnly = true)
    public TeamPreviewResponse getTeams(Long tournamentId, Long requesterId) {
        Optional<Tournament> found = tournamentRepository.findById(tournamentId);
        if (found.isEmpty()) {
            throw new ResourceNotFoundException("Tournament not found");
        }
        checkOrganizer(found.get(), requesterId);
        return buildResponse(found.get());
    }


    // ---------- HELPERS ----------
    private Tournament getTournamentForUpdate(Long tournamentId) {
        Optional<Tournament> found = tournamentRepository.findByIdForUpdate(tournamentId);
        if (found.isEmpty()) {
            throw new ResourceNotFoundException("Tournament not found");
        }
        return found.get();
    }


    private void checkOrganizer(Tournament tournament, Long requesterId) {
        if (!tournament.getOrganizer().getId().equals(requesterId)) {
            throw new ForbiddenOperationException("Only the tournament organizer can manage teams");
        }
    }

    private void checkTeamsEditable(Tournament tournament) {
        if (tournament.getStatus() != TournamentStatus.PLANNED) {
            throw new BusinessRuleException("Teams can only be changed while the tournament is PLANNED (teams may already be confirmed)");
        }
    }

    private void checkPlayerCount(TournamentFormat format, int count) {
        if (format == TournamentFormat.SINGLES) {
            if (count < 2) {
                throw new BusinessRuleException(
                        "Singles needs at least 2 players, but the roster has " + count);
            }
        } else {
            // % gives the remainder after dividing; count % 2 != 0 means "odd number"
            if (count < 4 || count % 2 != 0) {
                throw new BusinessRuleException(
                        "Doubles needs an even number of players (at least 4), but the roster has " + count);
            }
        }
    }

    // ---------- EDIT PREVIEW (rename / swap / move) ----------
    @Transactional
    public TeamPreviewResponse updatePreview(Long tournamentId, UpdateTeamsRequest request, Long requesterId) {

        Tournament tournament = getTournamentForUpdate(tournamentId);
        checkOrganizer(tournament, requesterId);
        checkTeamsEditable(tournament);

        Map<Long, Users> roster = loadRoster(tournamentId);
        int teamSize = teamSizeFor(tournament.getFormat());

        // STEP 1: validate everything before changing anything
        Set<String> usedNames = new HashSet<>();
        Set<Long> usedPlayers = new HashSet<>();

        for (TeamEditRequest teamRequest : request.getTeams()) {

            String name = teamRequest.getTeamName().trim();
            if (!usedNames.add(name.toLowerCase())) {          // add() returns false if it was already there
                throw new BusinessRuleException("Duplicate team name: " + name);
            }

            if (teamRequest.getPlayerIds().size() > teamSize) {
                throw new BusinessRuleException("Team '" + name + "' has " + teamRequest.getPlayerIds().size()
                        + " players, but a " + tournament.getFormat() + " team holds at most " + teamSize);
            }

            for (Long playerId : teamRequest.getPlayerIds()) {
                if (playerId == null || !roster.containsKey(playerId)) {
                    throw new BusinessRuleException("Player " + playerId + " is not in this tournament's roster");
                }
                if (!usedPlayers.add(playerId)) {
                    throw new BusinessRuleException("Player " + playerId + " is listed more than once");
                }
            }
        }

        // STEP 2: everything is valid, so replace the old preview (members first, then teams)
        teamMemberRepository.deleteAllByTournamentId(tournamentId);
        teamRepository.deleteAllByTournamentId(tournamentId);

        for (TeamEditRequest teamRequest : request.getTeams()) {
            Team team = new Team(tournament, teamRequest.getTeamName().trim());
            teamRepository.save(team);
            for (Long playerId : teamRequest.getPlayerIds()) {
                teamMemberRepository.save(new TeamMember(tournament, team, roster.get(playerId)));
            }
        }

        return buildResponse(tournament);
    }

    // ---------- CONFIRM ----------
    @Transactional
    public TeamPreviewResponse confirm(Long tournamentId, Long requesterId) {

        Tournament tournament = getTournamentForUpdate(tournamentId);
        checkOrganizer(tournament, requesterId);
        checkTeamsEditable(tournament);

        Map<Long, Users> roster = loadRoster(tournamentId);
        int teamSize = teamSizeFor(tournament.getFormat());

        List<Team> teams = teamRepository.findByTournamentIdOrderById(tournamentId);
        if (teams.isEmpty()) {
            throw new BusinessRuleException("There are no teams to confirm. Generate teams first");
        }

        // Count players per team and remember who is assigned
        List<TeamMember> members = teamMemberRepository.findAllWithPlayerByTournamentId(tournamentId);
        Map<Long, Integer> sizeByTeam = new HashMap<>();
        Set<Long> assigned = new HashSet<>();

        for (TeamMember member : members) {
            Long teamId = member.getTeam().getId();
            Long playerId = member.getPlayer().getId();

            if (!roster.containsKey(playerId)) {
                throw new BusinessRuleException("A team contains a player who is not a participant: " + playerId);
            }
            if (!assigned.add(playerId)) {
                throw new BusinessRuleException("Player " + playerId + " is in more than one team");
            }

            Integer current = sizeByTeam.get(teamId);
            sizeByTeam.put(teamId, current == null ? 1 : current + 1);
        }

        // Every roster player must be in a team
        List<String> notAssigned = new ArrayList<>();
        for (Users player : roster.values()) {
            if (!assigned.contains(player.getId())) {
                notAssigned.add(player.getUsername());
            }
        }
        if (!notAssigned.isEmpty()) {
            throw new BusinessRuleException("These players are not in any team: " + notAssigned);
        }

        // Every team must be exactly the right size
        for (Team team : teams) {
            Integer size = sizeByTeam.get(team.getId());
            int actual = (size == null) ? 0 : size;
            if (actual != teamSize) {
                throw new BusinessRuleException("Team '" + team.getName() + "' has " + actual
                        + " player(s) but needs exactly " + teamSize);
            }
        }

        // All checks passed: lock the teams in
        tournament.setStatus(TournamentStatus.TEAMS_CONFIRMED);
        tournamentRepository.save(tournament);

        return buildResponse(tournament);          // status in the response is now TEAMS_CONFIRMED
    }

    private TeamPreviewResponse buildResponse(Tournament tournament) {
        List<Team> teams = teamRepository.findByTournamentIdOrderById(tournament.getId());
        List<TeamMember> members = teamMemberRepository.findAllWithPlayerByTournamentId(tournament.getId());

        // Group the members by team id: teamId -> list of its members
        Map<Long, List<TeamMember>> membersByTeam = new HashMap<>();
        for (TeamMember member : members) {
            Long teamId = member.getTeam().getId();
            if (!membersByTeam.containsKey(teamId)) {
                membersByTeam.put(teamId, new ArrayList<>());
            }
            membersByTeam.get(teamId).add(member);
        }

        List<TeamResponse> teamResponses = new ArrayList<>();
        for (Team team : teams) {
            List<TeamPlayerResponse> playerResponses = new ArrayList<>();
            int skillTotal = 0;

            List<TeamMember> teamMembers = membersByTeam.get(team.getId());
            if (teamMembers != null) {
                for (TeamMember member : teamMembers) {
                    Users u = member.getPlayer();
                    TeamPlayerResponse p = new TeamPlayerResponse();
                    p.setPlayerId(u.getId());
                    p.setUsername(u.getUsername());
                    p.setSkillLevel(u.getLevel());
                    playerResponses.add(p);
                    skillTotal += SkillLevels.score(u.getLevel());
                }
            }

            TeamResponse tr = new TeamResponse();
            tr.setTeamId(team.getId());
            tr.setTeamName(team.getName());
            tr.setSkillTotal(skillTotal);
            tr.setPlayers(playerResponses);
            teamResponses.add(tr);
        }

        TeamPreviewResponse response = new TeamPreviewResponse();
        response.setTournamentId(tournament.getId());
        response.setStatus(tournament.getStatus() == TournamentStatus.PLANNED
                ? "TEAM_PREVIEW" : tournament.getStatus().name());
        response.setTeamCount(teamResponses.size());
        response.setTeams(teamResponses);
        return response;
    }

    // The confirmed players of this tournament, as playerId -> player
    private Map<Long, Users> loadRoster(Long tournamentId) {
        Map<Long, Users> roster = new LinkedHashMap<>();
        for (TournamentParticipant row : participantRepository.findAllWithPlayer(tournamentId)) {
            if (row.getStatus() == ParticipantStatus.CONFIRMED) {
                roster.put(row.getPlayer().getId(), row.getPlayer());
            }
        }
        return roster;
    }

    private int teamSizeFor(TournamentFormat format) {
        return format == TournamentFormat.SINGLES ? 1 : 2;
    }


}
