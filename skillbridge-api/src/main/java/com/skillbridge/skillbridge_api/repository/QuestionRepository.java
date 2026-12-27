package com.skillbridge.skillbridge_api.repository;

import com.skillbridge.skillbridge_api.entity.Question;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface QuestionRepository extends JpaRepository<Question, Long> {

    @Query("select q from Question q join fetch q.author join fetch q.skill order by q.createdAt desc, q.id desc")
    List<Question> findLatest(Pageable pageable);

    @Query("select q from Question q join fetch q.author join fetch q.skill "
            + "where q.skill.id = :skillId order by q.createdAt desc, q.id desc")
    List<Question> findLatestBySkill(@Param("skillId") Long skillId, Pageable pageable);

    @Query("select q from Question q join fetch q.author join fetch q.skill where q.id = :id")
    Optional<Question> findDetailById(@Param("id") Long id);
}
