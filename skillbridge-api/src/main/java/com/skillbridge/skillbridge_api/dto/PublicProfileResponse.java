package com.skillbridge.skillbridge_api.dto;

import java.util.List;

public record PublicProfileResponse(
        Long id,
        String name,
        String city,
        String bio,
        List<UserSkillResponse> offered,
        List<UserSkillResponse> wanted,
        double averageRating,
        long reviewCount,
        long answerCount,
        long acceptedAnswerCount) {
}
