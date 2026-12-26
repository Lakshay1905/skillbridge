package com.skillbridge.skillbridge_api.dto;

import com.skillbridge.skillbridge_api.enums.ExchangeStatus;

import java.time.LocalDate;
import java.util.List;

public record ExchangeDetailResponse(
        Long id,
        ExchangeStatus status,
        LocalDate startDate,
        LocalDate endDate,
        UserSummary partner,
        SkillResponse iTeach,
        SkillResponse iLearn,
        ProgressResponse progress,
        List<GoalResponse> goals,
        List<SessionResponse> sessions,
        List<ReviewResponse> reviews) {
}
