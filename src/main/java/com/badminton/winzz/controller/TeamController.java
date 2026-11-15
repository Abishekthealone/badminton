package com.badminton.winzz.controller;

import com.badminton.winzz.dto.TeamPreviewResponse;
import com.badminton.winzz.dto.UpdateTeamsRequest;
import com.badminton.winzz.models.Users;
import com.badminton.winzz.service.TeamService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tournaments/{tournamentId}/teams")
public class TeamController {

    @Autowired
    private TeamService teamService;

    @PostMapping("/generate")
    public TeamPreviewResponse generate(@PathVariable Long tournamentId,
                                        @AuthenticationPrincipal Users user) {
        return teamService.generate(tournamentId, user.getId());   // 200 OK: it's a preview, not a final resource
    }

    @GetMapping
    public TeamPreviewResponse getTeams(@PathVariable Long tournamentId,
                                        @AuthenticationPrincipal Users user) {
        return teamService.getTeams(tournamentId, user.getId());
    }


    @PutMapping("/preview")
    public TeamPreviewResponse updatePreview(@PathVariable Long tournamentId,
                                             @Valid @RequestBody UpdateTeamsRequest request,
                                             @AuthenticationPrincipal Users user) {
        return teamService.updatePreview(tournamentId, request, user.getId());
    }

    @PostMapping("/confirm")
    public TeamPreviewResponse confirm(@PathVariable Long tournamentId,
                                       @AuthenticationPrincipal Users user) {
        return teamService.confirm(tournamentId, user.getId());
    }

}
