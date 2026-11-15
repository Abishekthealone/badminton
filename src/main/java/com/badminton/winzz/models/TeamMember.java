package com.badminton.winzz.models;

import jakarta.persistence.*;

@Entity
@Table(name = "team_members",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_member_tournament_player",
                columnNames = {"tournament_id", "player_id"}),
        indexes = @Index(name = "idx_team_members_team", columnList = "team_id"))
public class TeamMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Stored here too (not only through team) so the database itself can enforce
    // "one player belongs to at most one team in a tournament"
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tournament_id", nullable = false)
    private Tournament tournament;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "team_id", nullable = false)
    private Team team;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "player_id", nullable = false)
    private Users player;

    public TeamMember() {
    }

    public TeamMember(Tournament tournament, Team team, Users player) {
        this.tournament = tournament;
        this.team = team;
        this.player = player;
    }


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Tournament getTournament() {
        return tournament;
    }

    public void setTournament(Tournament tournament) {
        this.tournament = tournament;
    }

    public Team getTeam() {
        return team;
    }

    public void setTeam(Team team) {
        this.team = team;
    }

    public Users getPlayer() {
        return player;
    }

    public void setPlayer(Users player) {
        this.player = player;
    }
}
