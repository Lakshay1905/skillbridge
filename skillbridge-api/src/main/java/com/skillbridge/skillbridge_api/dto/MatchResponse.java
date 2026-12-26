package com.skillbridge.skillbridge_api.dto;

import com.skillbridge.skillbridge_api.enums.MatchRelation;

import java.util.List;

public record MatchResponse(
        Long userId,
        String name,
        String city,
        String bio,
        int score,
        double averageRating,
        long reviewCount,
        MatchRelation relation,
        List<MatchSkillResponse> theyCanTeachMe,
        List<MatchSkillResponse> iCanTeachThem) {
}
