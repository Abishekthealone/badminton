package com.badminton.winzz.controller;

import com.badminton.winzz.dto.StandingsResponse;
import com.badminton.winzz.models.Users;
import com.badminton.winzz.service.StandingsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/standings")
public class StandingsController {


    @Autowired
    private StandingsService standingsService;

    @GetMapping({"/tournaments/{tournamentId}/standings",
            "/tournaments/{tournamentId}/leaderboard"})
    public StandingsResponse standings(@PathVariable Long tournamentId,
                                       @AuthenticationPrincipal Users user) {
        return standingsService.getStandings(tournamentId, user.getId());
    }
}
