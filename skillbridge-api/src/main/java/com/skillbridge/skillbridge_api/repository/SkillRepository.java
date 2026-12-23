package com.skillbridge.skillbridge_api.repository;

import com.skillbridge.skillbridge_api.entity.Skill;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SkillRepository extends JpaRepository<Skill, Long> {
    Optional<Skill> findByNameIgnoreCase(String name);
    List<Skill> findAllByOrderByNameAsc();
}
