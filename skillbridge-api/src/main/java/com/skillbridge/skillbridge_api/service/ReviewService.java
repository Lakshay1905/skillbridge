package com.skillbridge.skillbridge_api.service;

import com.skillbridge.skillbridge_api.dto.ReviewRequest;
import com.skillbridge.skillbridge_api.dto.ReviewResponse;
import com.skillbridge.skillbridge_api.entity.Exchange;
import com.skillbridge.skillbridge_api.entity.ExchangeRequest;
import com.skillbridge.skillbridge_api.entity.Review;
import com.skillbridge.skillbridge_api.entity.User;
import com.skillbridge.skillbridge_api.enums.ExchangeStatus;
import com.skillbridge.skillbridge_api.exception.ApiException;
import com.skillbridge.skillbridge_api.repository.ReviewRepository;
import com.skillbridge.skillbridge_api.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;
    private final ExchangeAccessService access;

    public ReviewService(ReviewRepository reviewRepository, UserRepository userRepository,
                         ExchangeAccessService access) {
        this.reviewRepository = reviewRepository;
        this.userRepository = userRepository;
        this.access = access;
    }

    @Transactional
    public ReviewResponse create(Long meId, Long exchangeId, ReviewRequest req) {
        Exchange exchange = access.requireParticipant(meId, exchangeId);
        if (exchange.getStatus() != ExchangeStatus.COMPLETED) {
            throw new ApiException(HttpStatus.CONFLICT, "You can review a partner after the exchange is completed");
        }
        if (reviewRepository.existsByExchangeIdAndReviewerId(exchangeId, meId)) {
            throw new ApiException(HttpStatus.CONFLICT, "You have already reviewed this exchange");
        }

        ExchangeRequest request = exchange.getRequest();
        User reviewee = request.getSender().getId().equals(meId) ? request.getReceiver() : request.getSender();
        User reviewer = userRepository.findById(meId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));

        Review review = new Review();
        review.setExchange(exchange);
        review.setReviewer(reviewer);
        review.setReviewee(reviewee);
        review.setRating(req.getRating());
        review.setFeedback(req.getFeedback() == null || req.getFeedback().isBlank() ? null : req.getFeedback().trim());
        return ReviewResponse.from(reviewRepository.save(review));
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> listForUser(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "User not found");
        }
        return reviewRepository.findByRevieweeIdWithUsers(userId).stream().map(ReviewResponse::from).toList();
    }
}
