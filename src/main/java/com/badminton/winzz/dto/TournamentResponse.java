package com.badminton.winzz.dto;

import com.badminton.winzz.models.Tournament;
import com.badminton.winzz.models.TournamentFormat;
import com.badminton.winzz.models.TournamentStatus;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

public class TournamentResponse {


    private Long id;
    private String name;
    private String venue;
    private TournamentFormat format;
    private LocalDate tournamentDate;
    private LocalTime startTime;
    private String description;
    private Integer maxPlayers;
    private TournamentStatus status;
    private OrganizerSummary organizer;
    private Instant createdAt;


    public TournamentResponse(Long id, String name, String venue, TournamentFormat format, LocalDate tournamentDate, LocalTime startTime, String description, Integer maxPlayers, TournamentStatus status, OrganizerSummary organizer, Instant createdAt) {
        this.id = id;
        this.name = name;
        this.venue = venue;
        this.format = format;
        this.tournamentDate = tournamentDate;
        this.startTime = startTime;
        this.description = description;
        this.maxPlayers = maxPlayers;
        this.status = status;
        this.organizer = organizer;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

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

    public TournamentStatus getStatus() {
        return status;
    }

    public OrganizerSummary getOrganizer() {
        return organizer;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public static TournamentResponse from(Tournament tournament) {

        OrganizerSummary organizer = new OrganizerSummary(
                tournament.getOrganizer().getId(),
                tournament.getOrganizer().getUsername()
        );

        return new TournamentResponse(
                tournament.getId(),
                tournament.getName(),
                tournament.getVenue(),
                tournament.getFormat(),
                tournament.getTournamentDate(),
                tournament.getStartTime(),
                tournament.getDescription(),
                tournament.getMaxPlayers(),
                tournament.getStatus(),
                organizer,
                tournament.getCreatedAt()
        );
    }
}
