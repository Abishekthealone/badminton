package com.badminton.winzz.service;

import com.badminton.winzz.dto.CreateTournamentRequest;
import com.badminton.winzz.dto.TournamentResponse;
import com.badminton.winzz.exeception.ForbiddenOperationException;
import com.badminton.winzz.exeception.ResourceNotFoundException;
import com.badminton.winzz.models.Tournament;
import com.badminton.winzz.models.TournamentFormat;
import com.badminton.winzz.models.TournamentStatus;
import com.badminton.winzz.repository.CustomerUserDetailsServiceRepository;
import com.badminton.winzz.repository.TournamentRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TournamentService {

    private final TournamentRepository tournamentRepository;

    private final CustomerUserDetailsServiceRepository customerUserDetailsServiceRepository;

    public TournamentService(TournamentRepository tournamentRepository, CustomerUserDetailsServiceRepository customerUserDetailsServiceRepository) {
        this.tournamentRepository = tournamentRepository;
        this.customerUserDetailsServiceRepository = customerUserDetailsServiceRepository;
    }

    @Transactional
    public TournamentResponse createTournament(CreateTournamentRequest req, Long organizerId) {

        validateMaxPlayers(req);

        Tournament t = new Tournament();
        t.setName(req.getName().trim());
        t.setVenue(req.getVenue().trim());
        t.setFormat(req.getFormat());
        t.setTournamentDate(req.getTournamentDate());
        t.setStartTime(req.getStartTime());
        t.setDescription(req.getDescription());
        t.setMaxPlayers(req.getMaxPlayers());
        t.setStatus(TournamentStatus.PLANNED);
        t.setOrganizer(customerUserDetailsServiceRepository.getReferenceById(organizerId));

        return TournamentResponse.from(tournamentRepository.save(t));
    }

    @Transactional
    public TournamentResponse get(Long id, Long requesterId) {
        Tournament t = tournamentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tournament not found"));
        if (!t.getOrganizer().getId().equals(requesterId)) {
            throw new ForbiddenOperationException("You do not have access to this tournament");
        }
        return TournamentResponse.from(t);
    }



    public List<Tournament> getAllTournaments() {
        return tournamentRepository.findAll();
    }

    public Tournament getTournament(Long id) {
        return tournamentRepository.findById(id).orElseThrow();
    }


    private void validateMaxPlayers(CreateTournamentRequest request) {

        Integer maxPlayers = request.getMaxPlayers();

        // No maximum player limit was provided
        if (maxPlayers == null) {
            return;
        }

        // Doubles requires at least 4 players and an even number
        if (request.getFormat() == TournamentFormat.DOUBLES) {

//            if (maxPlayers < 4 || maxPlayers % 2 != 0) {
//                throw new BusinessRuleException(
//                        "Doubles needs an even maxPlayers of at least 4");
//            }
        }
    }


    @Transactional
    public TournamentResponse getTournament(Long tournamentId, Long requesterId) throws ResourceNotFoundException {

        // Find tournament by ID
        Tournament tournament = tournamentRepository.findById(tournamentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Tournament not found " +tournamentId+" "));

        // Get the organizer's ID
        Long organizerId = tournament.getOrganizer().getId();

        // Check whether the logged-in user is the organizer
        if (!organizerId.equals(requesterId)) {
            throw new ForbiddenOperationException(
                    "You do not have access to this tournament");
        }

        // Return tournament details
        return TournamentResponse.from(tournament);
    }





}
