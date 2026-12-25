package com.skillbridge.skillbridge_api.dto;

import com.skillbridge.skillbridge_api.entity.LearningGoal;
import com.skillbridge.skillbridge_api.enums.GoalStatus;

import java.time.LocalDate;

public record GoalResponse(Long id, String title, String description, LocalDate targetDate,
                           GoalStatus status, UserSummary owner) {

    public static GoalResponse from(LearningGoal g) {
        return new GoalResponse(g.getId(), g.getTitle(), g.getDescription(), g.getTargetDate(),
                g.getStatus(), UserSummary.from(g.getUser()));
    }
}
