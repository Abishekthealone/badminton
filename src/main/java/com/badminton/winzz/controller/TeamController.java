package com.badminton.winzz.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import com.badminton.winzz.dto.TeamPreviewResponse;
import com.badminton.winzz.dto.UpdateTeamsRequest;
import com.badminton.winzz.models.Users;
import com.badminton.winzz.service.TeamService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Tag(name = "5. Teams", description = "Generate, edit and confirm teams (organizer only)")
@RestController
@RequestMapping("/api/tournaments/{tournamentId}/teams")
public class TeamController {

    @Autowired
    private TeamService teamService;

    @Operation(summary = "Generate a team preview", description = "SINGLES: one player per team. DOUBLES: needs an even number of players (min 4); strongest is paired with weakest. Replaces any old preview.")
    @PostMapping("/generate")
    public TeamPreviewResponse generate(@PathVariable Long tournamentId,
                                        @AuthenticationPrincipal Users user) {
        return teamService.generate(tournamentId, user.getId());   // 200 OK: it's a preview, not a final resource
    }

    @Operation(summary = "Get current teams", description = "Status is TEAM_PREVIEW while the tournament is PLANNED.")
    @GetMapping
    public TeamPreviewResponse getTeams(@PathVariable Long tournamentId,
                                        @AuthenticationPrincipal Users user) {
        return teamService.getTeams(tournamentId, user.getId());
    }


    @Operation(summary = "Edit the team preview", description = "Rename teams or move players. Every player must be in the roster and listed only once.")
    @PutMapping("/preview")
    public TeamPreviewResponse updatePreview(@PathVariable Long tournamentId,
                                             @Valid @RequestBody UpdateTeamsRequest request,
                                             @AuthenticationPrincipal Users user) {
        return teamService.updatePreview(tournamentId, request, user.getId());
    }

    @Operation(summary = "Confirm teams", description = "Every player must be in exactly one team of the correct size. Moves the tournament to TEAMS_CONFIRMED.")
    @PostMapping("/confirm")
    public TeamPreviewResponse confirm(@PathVariable Long tournamentId,
                                       @AuthenticationPrincipal Users user) {
        return teamService.confirm(tournamentId, user.getId());
    }

}
