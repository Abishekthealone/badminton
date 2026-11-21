package com.badminton.winzz.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import com.badminton.winzz.dto.*;
import com.badminton.winzz.models.Users;
import com.badminton.winzz.service.MatchService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "6. Matches", description = "Round-robin schedule and scoring")
@RestController
@RequestMapping("/api/matches")
public class MatchController {


    @Autowired
    private MatchService matchService;

    @Operation(summary = "Generate round-robin matches", description = "Organizer only. Tournament must be TEAMS_CONFIRMED. Can be done only once.")
    @PostMapping("/tournaments/{tournamentId}/matches/generate")
    public ResponseEntity<MatchListResponse> generate(@PathVariable Long tournamentId,
                                                      @AuthenticationPrincipal Users user) {
        MatchListResponse result = matchService.generate(tournamentId, user.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    @Operation(summary = "List matches", description = "Organizer or participant. Ordered by round, then match number.")
    @GetMapping("/tournaments/{tournamentId}/matches")
    public MatchListResponse list(@PathVariable Long tournamentId,
                                  @AuthenticationPrincipal Users user) {
        return matchService.list(tournamentId, user.getId());
    }

    @Operation(summary = "Get one match", description = "Organizer or participant.")
    @GetMapping("/matches/{matchId}")
    public MatchResponse getMatch(@PathVariable Long matchId,
                                  @AuthenticationPrincipal Users user) {
        return matchService.getMatch(matchId, user.getId());
    }

    @Operation(summary = "Enter or correct a score", description = "Organizer only. Valid game score: 21 with a 2-point lead, up to 30 (e.g. 21-19, 22-20, 30-29). The server decides the winner and records the change in score history.")
    @PutMapping("matches/{matchId}/score")
    public ScoreUpdateResponse updateScore(@PathVariable Long matchId,
                                           @Valid @RequestBody UpdateScoreRequest request,
                                           @AuthenticationPrincipal Users user) {
        return matchService.updateScore(matchId, request, user.getId());
    }

    @Operation(summary = "Score change history", description = "Organizer only. Newest change first.")
    @GetMapping("/{matchId}/score-history")
    public List<ScoreHistoryResponse> scoreHistory(@PathVariable Long matchId,
                                                   @AuthenticationPrincipal Users user) {
        return matchService.getScoreHistory(matchId, user.getId());
    }

}
