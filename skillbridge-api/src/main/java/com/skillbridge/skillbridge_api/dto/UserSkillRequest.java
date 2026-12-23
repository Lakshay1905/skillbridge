package com.skillbridge.skillbridge_api.dto;

import com.skillbridge.skillbridge_api.enums.ProficiencyLevel;
import com.skillbridge.skillbridge_api.enums.SkillType;
import jakarta.validation.constraints.NotNull;

public class UserSkillRequest {

    @NotNull(message = "Skill is required")
    private Long skillId;

    @NotNull(message = "Type is required (OFFERED or WANTED)")
    private SkillType type;

    @NotNull(message = "Proficiency is required")
    private ProficiencyLevel proficiency;

    public Long getSkillId() { return skillId; }
    public void setSkillId(Long skillId) { this.skillId = skillId; }
    public SkillType getType() { return type; }
    public void setType(SkillType type) { this.type = type; }
    public ProficiencyLevel getProficiency() { return proficiency; }
    public void setProficiency(ProficiencyLevel proficiency) { this.proficiency = proficiency; }
}
