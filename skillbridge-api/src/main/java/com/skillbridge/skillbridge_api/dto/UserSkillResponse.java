package com.skillbridge.skillbridge_api.dto;

import com.skillbridge.skillbridge_api.entity.UserSkill;
import com.skillbridge.skillbridge_api.enums.ProficiencyLevel;
import com.skillbridge.skillbridge_api.enums.SkillType;

public record UserSkillResponse(Long id, SkillResponse skill, SkillType type, ProficiencyLevel proficiency) {

    public static UserSkillResponse from(UserSkill us) {
        return new UserSkillResponse(us.getId(), SkillResponse.from(us.getSkill()), us.getType(), us.getProficiency());
    }
}
