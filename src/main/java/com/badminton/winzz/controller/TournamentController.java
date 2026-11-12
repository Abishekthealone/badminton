package com.badminton.winzz.controller;

import com.badminton.winzz.dto.CreateTournamentRequest;
import com.badminton.winzz.dto.TournamentResponse;
import com.badminton.winzz.models.Tournament;
import com.badminton.winzz.models.Users;
import com.badminton.winzz.service.TournamentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/tournaments")
public class TournamentController {


    private final TournamentService tournamentService;

    TournamentController(TournamentService tournamentService){
        this.tournamentService=tournamentService;
    }


    @PostMapping("/new")
    public ResponseEntity<TournamentResponse> createTournament(
            @Valid @RequestBody CreateTournamentRequest request,
            @AuthenticationPrincipal Users loggedInUser) {

        Long organizerId = loggedInUser.getId();

        TournamentResponse tournament =
                tournamentService.createTournament(request, organizerId);

        // Return HTTP 201 (Created) with the tournament details
        URI location = URI.create("/api/tournaments/" + tournament.getId());

        return ResponseEntity.created(location).body(tournament);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TournamentResponse> getTournament(
            @PathVariable Long id,
            @AuthenticationPrincipal Users loggedInUser) {

        // Get the ID of the logged-in user
        Long requesterId = loggedInUser.getId();

        // Ask the service to find the tournament
        TournamentResponse tournament =
                tournamentService.get(id, requesterId);

        return ResponseEntity.ok(tournament);
    }



}
