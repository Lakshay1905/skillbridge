package com.skillbridge.skillbridge_api.repository;

import com.skillbridge.skillbridge_api.entity.User;
import com.skillbridge.skillbridge_api.enums.SkillType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);

    @Query("""
            select u from User u
            where u.id <> :meId
              and exists (select 1 from UserSkill o
                          where o.user = u and o.type = :offered and o.skill.id in :myWantedIds)
              and exists (select 1 from UserSkill w
                          where w.user = u and w.type = :wanted and w.skill.id in :myOfferedIds)
            """)
    List<User> findMatchCandidates(@Param("meId") Long meId,
                                   @Param("offered") SkillType offered,
                                   @Param("wanted") SkillType wanted,
                                   @Param("myWantedIds") Collection<Long> myWantedIds,
                                   @Param("myOfferedIds") Collection<Long> myOfferedIds);
}
