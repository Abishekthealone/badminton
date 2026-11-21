package com.badminton.winzz.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import com.badminton.winzz.dto.ScoreboardResponse;
import com.badminton.winzz.models.Users;
import com.badminton.winzz.service.ScoreboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "7. Results", description = "Standings and scoreboard")
@RestController
@RequestMapping("/api/scoreboard")
public class ScoreboardController {

    @Autowired
    private ScoreboardService scoreboardService;

    @Operation(summary = "Get the full scoreboard", description = "Organizer or participant. Rounds, standings, progress, and champions (when COMPLETED).")
    @GetMapping("/{tournamentId}/scoreboard")
    public ScoreboardResponse scoreboard(@PathVariable Long tournamentId,
                                         @AuthenticationPrincipal Users user) {
        return scoreboardService.getScoreboard(tournamentId, user.getId());
    }
}
