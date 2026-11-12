package com.badminton.winzz.dto;

import com.badminton.winzz.models.TournamentFormat;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;

public class CreateTournamentRequest {

    @NotBlank
    @Size(max = 100)
    private String name;

    @NotBlank
    @Size(max = 150)
    private String venue;

    @NotNull
    private TournamentFormat format;

    @NotNull
    @FutureOrPresent
    private LocalDate tournamentDate;

    @NotNull
    private LocalTime startTime;

    @Size(max = 500)
    private String description;

    @Min(2)
    private Integer maxPlayers;

    // Default constructor
    public CreateTournamentRequest() {
    }

    // Parameterized constructor
    public CreateTournamentRequest(
            String name,
            String venue,
            TournamentFormat format,
            LocalDate tournamentDate,
            LocalTime startTime,
            String description,
            Integer maxPlayers) {

        this.name = name;
        this.venue = venue;
        this.format = format;
        this.tournamentDate = tournamentDate;
        this.startTime = startTime;
        this.description = description;
        this.maxPlayers = maxPlayers;
    }

    // Getters
    public String getName() {
        return name;
    }

    public String getVenue() {
        return venue;
    }

    public TournamentFormat getFormat() {
        return format;
    }

    public LocalDate getTournamentDate() {
        return tournamentDate;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public String getDescription() {
        return description;
    }

    public Integer getMaxPlayers() {
        return maxPlayers;
    }
}
