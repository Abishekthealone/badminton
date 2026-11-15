package com.badminton.winzz.repository;

import com.badminton.winzz.models.MatchScoreHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MatchScoreHistoryRepository extends JpaRepository<MatchScoreHistory, Long> {

    @Query("select h from MatchScoreHistory h join fetch h.changedBy " +
            "where h.match.id = :matchId order by h.id desc")
    List<MatchScoreHistory> findAllByMatchId(@Param("matchId") Long matchId);
}
