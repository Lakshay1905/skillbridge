package com.skillbridge.skillbridge_api.repository;

import com.skillbridge.skillbridge_api.entity.AnswerVote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface AnswerVoteRepository extends JpaRepository<AnswerVote, Long> {

    @Query("select v.answer.id, count(v) from AnswerVote v where v.answer.id in :answerIds group by v.answer.id")
    List<Object[]> countsByAnswer(@Param("answerIds") Collection<Long> answerIds);

    @Query("select v.answer.id from AnswerVote v where v.user.id = :userId and v.answer.id in :answerIds")
    List<Long> findVotedAnswerIds(@Param("userId") Long userId, @Param("answerIds") Collection<Long> answerIds);

    long countByAnswerId(Long answerId);

    boolean existsByAnswerIdAndUserId(Long answerId, Long userId);

    Optional<AnswerVote> findByAnswerIdAndUserId(Long answerId, Long userId);

    @Modifying
    @Query("delete from AnswerVote v where v.answer.id in :answerIds")
    void deleteByAnswerIds(@Param("answerIds") Collection<Long> answerIds);
}
