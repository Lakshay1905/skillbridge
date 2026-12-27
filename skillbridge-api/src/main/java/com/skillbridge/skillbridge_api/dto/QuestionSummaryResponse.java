package com.skillbridge.skillbridge_api.dto;

import com.skillbridge.skillbridge_api.entity.Question;

import java.time.LocalDateTime;

public record QuestionSummaryResponse(Long id, String title, String excerpt, SkillResponse skill, UserSummary author,
                                      LocalDateTime createdAt, int answerCount, boolean answered) {

    private static final int EXCERPT_LENGTH = 160;

    private static String excerptOf(String body) {
        String text = body == null ? "" : body.strip().replaceAll("\\s+", " ");
        return text.length() <= EXCERPT_LENGTH ? text : text.substring(0, EXCERPT_LENGTH).stripTrailing() + "...";
    }

    public static QuestionSummaryResponse from(Question q, int answerCount, boolean answered) {
        return new QuestionSummaryResponse(q.getId(), q.getTitle(), excerptOf(q.getBody()), SkillResponse.from(q.getSkill()),
                UserSummary.from(q.getAuthor()), q.getCreatedAt(), answerCount, answered);
    }
}
