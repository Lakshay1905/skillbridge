package com.skillbridge.skillbridge_api.dto;

import com.skillbridge.skillbridge_api.enums.ProficiencyLevel;

public record MatchSkillResponse(Long id, String name, ProficiencyLevel level) {
}
