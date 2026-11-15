package com.badminton.winzz.repository;

import com.badminton.winzz.models.TeamMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TeamMemberRepository extends JpaRepository<TeamMember, Long> {

    @Query("select m from TeamMember m join fetch m.player " +
            "where m.tournament.id = :tournamentId order by m.team.id, m.id")
    List<TeamMember> findAllWithPlayerByTournamentId(@Param("tournamentId") Long tournamentId);

    @Modifying
    @Query("delete from TeamMember m where m.tournament.id = :tournamentId")
    void deleteAllByTournamentId(@Param("tournamentId") Long tournamentId);
}
