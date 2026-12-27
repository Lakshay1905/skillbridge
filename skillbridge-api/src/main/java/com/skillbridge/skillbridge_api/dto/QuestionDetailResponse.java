package com.skillbridge.skillbridge_api.dto;

import com.skillbridge.skillbridge_api.entity.Question;

import java.time.LocalDateTime;
import java.util.List;

public record QuestionDetailResponse(Long id, String title, String body, SkillResponse skill, UserSummary author,
                                     LocalDateTime createdAt, List<AnswerResponse> answers) {

    public static QuestionDetailResponse from(Question q, List<AnswerResponse> answers) {
        return new QuestionDetailResponse(q.getId(), q.getTitle(), q.getBody(), SkillResponse.from(q.getSkill()),
                UserSummary.from(q.getAuthor()), q.getCreatedAt(), answers);
    }
}
