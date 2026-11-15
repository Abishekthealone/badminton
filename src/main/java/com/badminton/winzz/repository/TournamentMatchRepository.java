package com.badminton.winzz.repository;

import com.badminton.winzz.models.MatchStatus;
import com.badminton.winzz.models.TournamentMatch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface TournamentMatchRepository extends JpaRepository<TournamentMatch, Long> {

    // One query loads each match together with both teams and the winner (no many small queries)
    @Query("select m from TournamentMatch m " +
            "join fetch m.team1 join fetch m.team2 left join fetch m.winner " +
            "where m.tournament.id = :tournamentId " +
            "order by m.roundNumber, m.matchNumber")
    List<TournamentMatch> findAllByTournamentIdWithTeams(@Param("tournamentId") Long tournamentId);

    @Query("select m from TournamentMatch m " +
            "join fetch m.team1 join fetch m.team2 left join fetch m.winner " +
            "where m.id = :matchId")
    Optional<TournamentMatch> findByIdWithTeams(@Param("matchId") Long matchId);

    boolean existsByTournamentId(Long tournamentId);

    // Gets only the tournament id, so we can lock the tournament BEFORE loading the match
    @Query("select m.tournament.id from TournamentMatch m where m.id = :matchId")
    Optional<Long> findTournamentIdByMatchId(@Param("matchId") Long matchId);

    long countByTournamentIdAndStatusIn(Long tournamentId, Collection<MatchStatus> statuses);
}
