package com.badminton.winzz.service;

import com.badminton.winzz.dto.AddParticipantsRequest;
import com.badminton.winzz.dto.ParticipantListResponse;
import com.badminton.winzz.dto.ParticipantResponse;
import com.badminton.winzz.exeception.BusinessRuleException;
import com.badminton.winzz.exeception.ConflictException;
import com.badminton.winzz.exeception.ForbiddenOperationException;
import com.badminton.winzz.exeception.ResourceNotFoundException;
import com.badminton.winzz.models.Tournament;
import com.badminton.winzz.models.TournamentParticipant;
import com.badminton.winzz.models.TournamentStatus;
import com.badminton.winzz.models.Users;
import com.badminton.winzz.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class ParticipantService {


    @Autowired
    private TournamentRepository tournamentRepository;

    @Autowired
    private TournamentParticipantRepository participantRepository;

    @Autowired
    private TeamRepository teamRepository;

    @Autowired
    private TeamMemberRepository teamMemberRepository;


    @Autowired
    private CustomerUserDetailsServiceRepository customerUserDetailsServiceRepository;

    @Transactional(readOnly = true)
    public ParticipantListResponse list(Long tournamentId, Long requesterId) {
        Optional<Tournament> found = tournamentRepository.findById(tournamentId);
        if (found.isEmpty()) {
            throw new ResourceNotFoundException("Tournament not found");
        }
        Tournament tournament = found.get();
        checkOrganizer(tournament, requesterId);
        return buildResponse(tournament);
    }




    @Transactional
    public ParticipantListResponse add(Long tournamentId, AddParticipantsRequest request, Long requesterId){


        Tournament tournament = getTournamentForUpdate(tournamentId);   // locked row
        checkOrganizer(tournament, requesterId);
        checkRosterEditable(tournament);

        // Set removes duplicates, e.g. [2, 2, 3] becomes {2, 3}
        Set<Long> playerIds = new LinkedHashSet<>(request.getPlayerIds());

        // Rule: every player id must exist
        List<Users> users = customerUserDetailsServiceRepository.findAllById(playerIds);
        if (users.size() != playerIds.size()) {
            Set<Long> missing = new LinkedHashSet<>(playerIds);
            for (Users u : users) {
                missing.remove(u.getId());
            }
            throw new ResourceNotFoundException("Players not found: " + missing);
        }

        // Rule: nobody can already be in this tournament
        Set<Long> alreadyIn = participantRepository.findExistingPlayerIds(tournamentId, playerIds);
        if (!alreadyIn.isEmpty()) {
            throw new ConflictException("Already in this tournament: " + alreadyIn);
        }

        // Rule: roster cannot exceed maxPlayers
        long currentCount = participantRepository.countByTournamentId(tournamentId);
        Integer max = tournament.getMaxPlayers();
        if (max != null && currentCount + playerIds.size() > max) {
            throw new BusinessRuleException("Roster limit exceeded: max " + max
                    + ", current " + currentCount + ", trying to add " + playerIds.size());
        }

        for (Users user : users) {
            participantRepository.save(new TournamentParticipant(tournament, user));
        }
        clearTeamPreview(tournamentId);
        return buildResponse(tournament);


    }

    // ---------- HELPER METHODS ----------
    private Tournament getTournamentForUpdate(Long tournamentId) {
        Optional<Tournament> found = tournamentRepository.findByIdForUpdate(tournamentId);
        if (found.isEmpty()) {
            throw new ResourceNotFoundException("Tournament not found");
        }
        return found.get();
    }

    private void checkOrganizer(Tournament tournament, Long requesterId) {
        if (!tournament.getOrganizer().getId().equals(requesterId)) {
            throw new ForbiddenOperationException("Only the tournament organizer can manage the roster");
        }
    }

    private void checkRosterEditable(Tournament tournament) {
        if (tournament.getStatus() != TournamentStatus.PLANNED) {
            throw new BusinessRuleException("Roster can only be changed while the tournament is PLANNED");
        }
    }

    private ParticipantListResponse buildResponse(Tournament tournament) {
        List<TournamentParticipant> rows = participantRepository.findAllWithPlayer(tournament.getId());

        List<ParticipantResponse> items = new ArrayList<>();
        for (TournamentParticipant row : rows) {
            Users u = row.getPlayer();
            ParticipantResponse item = new ParticipantResponse();
            item.setPlayerId(u.getId());
            item.setUsername(u.getUsername());
            item.setFirstName(u.getFirstName());
            item.setLastName(u.getLastName());
            item.setLevel(u.getLevel());
            item.setStatus(row.getStatus());
            item.setAddedAt(row.getAddedAt());
            items.add(item);
        }

        ParticipantListResponse response = new ParticipantListResponse();
        response.setTournamentId(tournament.getId());
        response.setMaxPlayers(tournament.getMaxPlayers());
        response.setCount(items.size());
        response.setParticipants(items);
        return response;
    }

    @Transactional
    public void remove(Long tournamentId, Long playerId, Long requesterId) {

        Tournament tournament = getTournamentForUpdate(tournamentId);
        checkOrganizer(tournament, requesterId);
        checkRosterEditable(tournament);

        Optional<TournamentParticipant> found =
                participantRepository.findByTournamentIdAndPlayerId(tournamentId, playerId);
        if (found.isEmpty()) {
            throw new ResourceNotFoundException("Player is not in this tournament");
        }
        participantRepository.delete(found.get());
    }

    private void clearTeamPreview(Long tournamentId) {
        teamMemberRepository.deleteAllByTournamentId(tournamentId);
        teamRepository.deleteAllByTournamentId(tournamentId);
    }


}


