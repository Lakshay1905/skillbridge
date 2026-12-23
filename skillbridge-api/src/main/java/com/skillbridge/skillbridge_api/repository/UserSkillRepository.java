package com.skillbridge.skillbridge_api.repository;

import com.skillbridge.skillbridge_api.entity.UserSkill;
import com.skillbridge.skillbridge_api.enums.SkillType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface UserSkillRepository extends JpaRepository<UserSkill, Long> {

    @Query("select us from UserSkill us join fetch us.skill where us.user.id = :userId order by us.skill.name")
    List<UserSkill> findByUserIdWithSkill(@Param("userId") Long userId);

    @Query("select us from UserSkill us join fetch us.skill where us.user.id in :userIds")
    List<UserSkill> findByUserIdInWithSkill(@Param("userIds") Collection<Long> userIds);

    boolean existsByUserIdAndSkillId(Long userId, Long skillId);

    boolean existsByUserIdAndSkillIdAndType(Long userId, Long skillId, SkillType type);
}
