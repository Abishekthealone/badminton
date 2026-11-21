package com.badminton.winzz.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import com.badminton.winzz.dto.AddParticipantsRequest;
import com.badminton.winzz.dto.ParticipantListResponse;
import com.badminton.winzz.models.Users;
import com.badminton.winzz.service.ParticipantService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Tag(name = "4. Participants", description = "Manage the tournament roster (organizer only, PLANNED only)")
@RestController
@RequestMapping("/api/tournaments/{tournamentId}/participants")
public class ParticipantController {


    @Autowired
    private ParticipantService participantService;


    @Operation(summary = "List participants", description = "Organizer only.")
    @GetMapping
    public ParticipantListResponse list(@PathVariable Long tournamentId,
                                        @AuthenticationPrincipal Users user) {
        return participantService.list(tournamentId, user.getId());
    }


    @Operation(summary = "Add players", description = "Adds 1-50 registered users. Fails if a player is already in, or maxPlayers would be exceeded. Clears any team preview.")
    @PostMapping
    public ResponseEntity<ParticipantListResponse> add(@PathVariable Long tournamentId,
                                                       @Valid @RequestBody AddParticipantsRequest request,
                                                       @AuthenticationPrincipal Users user) {
        ParticipantListResponse result = participantService.add(tournamentId, request, user.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    @Operation(summary = "Remove a player", description = "Returns 204 on success.")
    @DeleteMapping("/{playerId}")
    public ResponseEntity<Void> remove(@PathVariable Long tournamentId,
                                       @PathVariable Long playerId,
                                       @AuthenticationPrincipal Users user) {
        participantService.remove(tournamentId, playerId, user.getId());
        return ResponseEntity.noContent().build();     // 204: success, nothing to return
    }


}
