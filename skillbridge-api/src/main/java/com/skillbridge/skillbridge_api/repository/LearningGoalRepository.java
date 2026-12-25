package com.skillbridge.skillbridge_api.repository;

import com.skillbridge.skillbridge_api.entity.LearningGoal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface LearningGoalRepository extends JpaRepository<LearningGoal, Long> {

    @Query("select g from LearningGoal g join fetch g.user where g.exchange.id = :exchangeId order by g.id")
    List<LearningGoal> findByExchangeIdWithUser(@Param("exchangeId") Long exchangeId);

    @Query("select g.exchange.id, g.status, count(g) from LearningGoal g "
            + "where g.exchange.id in :exchangeIds group by g.exchange.id, g.status")
    List<Object[]> countByExchangeAndStatus(@Param("exchangeIds") Collection<Long> exchangeIds);
}
