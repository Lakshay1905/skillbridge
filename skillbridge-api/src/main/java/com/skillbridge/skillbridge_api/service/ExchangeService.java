package com.skillbridge.skillbridge_api.service;

import com.skillbridge.skillbridge_api.dto.*;
import com.skillbridge.skillbridge_api.entity.Exchange;
import com.skillbridge.skillbridge_api.entity.ExchangeRequest;
import com.skillbridge.skillbridge_api.enums.ExchangeStatus;
import com.skillbridge.skillbridge_api.exception.ApiException;
import com.skillbridge.skillbridge_api.repository.ExchangeRepository;
import com.skillbridge.skillbridge_api.repository.LearningGoalRepository;
import com.skillbridge.skillbridge_api.repository.ReviewRepository;
import com.skillbridge.skillbridge_api.repository.SessionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
public class ExchangeService {

    private final ExchangeRepository exchangeRepository;
    private final ExchangeAccessService access;
    private final ProgressService progressService;
    private final LearningGoalRepository goalRepository;
    private final SessionRepository sessionRepository;
    private final ReviewRepository reviewRepository;

    public ExchangeService(ExchangeRepository exchangeRepository, ExchangeAccessService access,
                           ProgressService progressService, LearningGoalRepository goalRepository,
                           SessionRepository sessionRepository, ReviewRepository reviewRepository) {
        this.exchangeRepository = exchangeRepository;
        this.access = access;
        this.progressService = progressService;
        this.goalRepository = goalRepository;
        this.sessionRepository = sessionRepository;
        this.reviewRepository = reviewRepository;
    }

    @Transactional(readOnly = true)
    public List<ExchangeSummaryResponse> listMine(Long meId) {
        List<Exchange> exchanges = exchangeRepository.findAllOfUser(meId);
        Map<Long, ProgressResponse> progress =
                progressService.forExchanges(exchanges.stream().map(Exchange::getId).toList());
        return exchanges.stream()
                .map(e -> ExchangeSummaryResponse.from(e, meId,
                        progress.getOrDefault(e.getId(), ProgressService.empty())))
                .toList();
    }

    @Transactional(readOnly = true)
    public ExchangeDetailResponse getDetail(Long meId, Long exchangeId) {
        Exchange exchange = access.requireParticipant(meId, exchangeId);
        ExchangeRequest r = exchange.getRequest();
        boolean iAmSender = r.getSender().getId().equals(meId);

        List<GoalResponse> goals = goalRepository.findByExchangeIdWithUser(exchangeId).stream()
                .map(GoalResponse::from).toList();
        List<SessionResponse> sessions = sessionRepository.findByExchangeIdOrderByScheduledAtAsc(exchangeId).stream()
                .map(SessionResponse::from).toList();

        return new ExchangeDetailResponse(
                exchange.getId(), exchange.getStatus(), exchange.getStartDate(), exchange.getEndDate(),
                UserSummary.from(iAmSender ? r.getReceiver() : r.getSender()),
                SkillResponse.from(iAmSender ? r.getOfferedSkill() : r.getWantedSkill()),
                SkillResponse.from(iAmSender ? r.getWantedSkill() : r.getOfferedSkill()),
                progressService.forExchange(exchangeId),
                goals, sessions,
                reviewRepository.findByExchangeIdWithUsers(exchangeId).stream().map(ReviewResponse::from).toList());
    }

    @Transactional
    public ExchangeDetailResponse complete(Long meId, Long exchangeId) {
        Exchange exchange = access.requireParticipant(meId, exchangeId);
        if (exchange.getStatus() == ExchangeStatus.COMPLETED) {
            throw new ApiException(HttpStatus.CONFLICT, "This exchange is already completed");
        }
        exchange.setStatus(ExchangeStatus.COMPLETED);
        exchange.setEndDate(LocalDate.now());
        return getDetail(meId, exchangeId);
    }
}
