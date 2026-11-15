package com.badminton.winzz.controller;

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

@RestController
@RequestMapping("/api/matches")
public class MatchController {


    @Autowired
    private MatchService matchService;

    @PostMapping("/tournaments/{tournamentId}/matches/generate")
    public ResponseEntity<MatchListResponse> generate(@PathVariable Long tournamentId,
                                                      @AuthenticationPrincipal Users user) {
        MatchListResponse result = matchService.generate(tournamentId, user.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    @GetMapping("/tournaments/{tournamentId}/matches")
    public MatchListResponse list(@PathVariable Long tournamentId,
                                  @AuthenticationPrincipal Users user) {
        return matchService.list(tournamentId, user.getId());
    }

    @GetMapping("/matches/{matchId}")
    public MatchResponse getMatch(@PathVariable Long matchId,
                                  @AuthenticationPrincipal Users user) {
        return matchService.getMatch(matchId, user.getId());
    }

    @PutMapping("matches/{matchId}/score")
    public ScoreUpdateResponse updateScore(@PathVariable Long matchId,
                                           @Valid @RequestBody UpdateScoreRequest request,
                                           @AuthenticationPrincipal Users user) {
        return matchService.updateScore(matchId, request, user.getId());
    }

    @GetMapping("/{matchId}/score-history")
    public List<ScoreHistoryResponse> scoreHistory(@PathVariable Long matchId,
                                                   @AuthenticationPrincipal Users user) {
        return matchService.getScoreHistory(matchId, user.getId());
    }

}
