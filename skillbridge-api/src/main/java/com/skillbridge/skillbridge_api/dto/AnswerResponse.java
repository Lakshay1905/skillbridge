package com.skillbridge.skillbridge_api.dto;

import com.skillbridge.skillbridge_api.entity.Answer;

import java.time.LocalDateTime;

public record AnswerResponse(Long id, String body, UserSummary author, LocalDateTime createdAt,
                             long votes, boolean votedByMe, boolean accepted) {

    public static AnswerResponse from(Answer a, long votes, boolean votedByMe) {
        return new AnswerResponse(a.getId(), a.getBody(), UserSummary.from(a.getAuthor()), a.getCreatedAt(),
                votes, votedByMe, a.isAccepted());
    }
}
