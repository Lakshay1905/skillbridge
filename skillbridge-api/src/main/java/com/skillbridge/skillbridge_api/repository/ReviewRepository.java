package com.skillbridge.skillbridge_api.repository;

import com.skillbridge.skillbridge_api.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    @Query("select avg(r.rating) from Review r where r.reviewee.id = :userId")
    Double averageRatingForUser(@Param("userId") Long userId);

    @Query("select r.reviewee.id, avg(r.rating), count(r) from Review r "
            + "where r.reviewee.id in :userIds group by r.reviewee.id")
    List<Object[]> ratingSummaries(@Param("userIds") Collection<Long> userIds);

    long countByRevieweeId(Long userId);

    boolean existsByExchangeIdAndReviewerId(Long exchangeId, Long reviewerId);

    @Query("select r from Review r join fetch r.reviewer join fetch r.reviewee "
            + "where r.exchange.id = :exchangeId order by r.id")
    List<Review> findByExchangeIdWithUsers(@Param("exchangeId") Long exchangeId);

    @Query("select r from Review r join fetch r.reviewer join fetch r.reviewee "
            + "where r.reviewee.id = :userId order by r.createdAt desc, r.id desc")
    List<Review> findByRevieweeIdWithUsers(@Param("userId") Long userId);
}
