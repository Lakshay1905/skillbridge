package com.skillbridge.skillbridge_api.dto;

import com.skillbridge.skillbridge_api.entity.Review;

import java.time.LocalDateTime;

public record ReviewResponse(Long id, UserSummary reviewer, UserSummary reviewee,
                             int rating, String feedback, LocalDateTime createdAt) {

    public static ReviewResponse from(Review r) {
        return new ReviewResponse(r.getId(), UserSummary.from(r.getReviewer()), UserSummary.from(r.getReviewee()),
                r.getRating(), r.getFeedback(), r.getCreatedAt());
    }
}
