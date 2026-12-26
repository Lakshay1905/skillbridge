package com.skillbridge.skillbridge_api.controller;

import com.skillbridge.skillbridge_api.dto.ReviewRequest;
import com.skillbridge.skillbridge_api.dto.ReviewResponse;
import com.skillbridge.skillbridge_api.service.ReviewService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/exchanges/{exchangeId}/reviews")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewResponse create(@AuthenticationPrincipal Long userId, @PathVariable Long exchangeId,
                                 @Valid @RequestBody ReviewRequest req) {
        return reviewService.create(userId, exchangeId, req);
    }
}
