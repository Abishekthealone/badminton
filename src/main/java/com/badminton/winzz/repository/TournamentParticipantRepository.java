package com.badminton.winzz.repository;

import com.badminton.winzz.models.TournamentParticipant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface TournamentParticipantRepository extends JpaRepository<TournamentParticipant, Long> {

    // join fetch loads each participant's user in the same query (avoids many small queries)
    @Query("select p from TournamentParticipant p join fetch p.player " +
            "where p.tournament.id = :tournamentId order by p.addedAt")
    List<TournamentParticipant> findAllWithPlayer(@Param("tournamentId") Long tournamentId);

    long countByTournamentId(Long tournamentId);

    @Query("select p.player.id from TournamentParticipant p " +
            "where p.tournament.id = :tournamentId and p.player.id in :playerIds")
    Set<Long> findExistingPlayerIds(@Param("tournamentId") Long tournamentId,
                                    @Param("playerIds") Collection<Long> playerIds);

    Optional<TournamentParticipant> findByTournamentIdAndPlayerId(Long tournamentId, Long playerId);
}
