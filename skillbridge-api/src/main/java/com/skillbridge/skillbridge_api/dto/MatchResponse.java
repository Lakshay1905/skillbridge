package com.skillbridge.skillbridge_api.dto;


import java.util.List;

public record MatchResponse(
        Long userId,
        String name,
        String city,
        String bio,
        int score,
        List<MatchSkillResponse> theyCanTeachMe,
        List<MatchSkillResponse> iCanTeachThem) {
}
