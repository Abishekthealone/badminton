package com.badminton.winzz.repository;

import com.badminton.winzz.dto.TeamResponse;
import com.badminton.winzz.models.Team;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TeamRepository extends JpaRepository<Team,Long> {



    List<Team> findByTournamentIdOrderById(Long tournamentId);

    @Modifying
    @Query("delete from Team t where t.tournament.id = :tournamentId")
    void deleteAllByTournamentId(@Param("tournamentId") Long tournamentId);
}
