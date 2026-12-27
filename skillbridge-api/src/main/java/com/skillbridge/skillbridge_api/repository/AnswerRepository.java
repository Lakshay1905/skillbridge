package com.skillbridge.skillbridge_api.repository;

import com.skillbridge.skillbridge_api.entity.Answer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface AnswerRepository extends JpaRepository<Answer, Long> {

    @Query("select a from Answer a join fetch a.author where a.question.id = :questionId order by a.createdAt, a.id")
    List<Answer> findByQuestionIdWithAuthor(@Param("questionId") Long questionId);

    @Query("select a.question.id, count(a), sum(case when a.accepted = true then 1 else 0 end) from Answer a "
            + "where a.question.id in :questionIds group by a.question.id")
    List<Object[]> countsByQuestion(@Param("questionIds") Collection<Long> questionIds);

    @Query("select a from Answer a where a.question.id = :questionId and a.accepted = true")
    List<Answer> findAcceptedOfQuestion(@Param("questionId") Long questionId);

    @Query("select a.id from Answer a where a.question.id = :questionId")
    List<Long> findIdsByQuestionId(@Param("questionId") Long questionId);

    boolean existsByQuestionIdAndAuthorId(Long questionId, Long authorId);

    long countByAuthorId(Long authorId);

    long countByAuthorIdAndAcceptedTrue(Long authorId);

    @Modifying
    @Query("delete from Answer a where a.question.id = :questionId")
    void deleteByQuestionId(@Param("questionId") Long questionId);
}
