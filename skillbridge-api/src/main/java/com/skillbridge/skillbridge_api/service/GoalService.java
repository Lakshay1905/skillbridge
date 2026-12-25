package com.skillbridge.skillbridge_api.service;

import com.skillbridge.skillbridge_api.dto.GoalRequest;
import com.skillbridge.skillbridge_api.dto.GoalResponse;
import com.skillbridge.skillbridge_api.entity.Exchange;
import com.skillbridge.skillbridge_api.entity.LearningGoal;
import com.skillbridge.skillbridge_api.enums.GoalStatus;
import com.skillbridge.skillbridge_api.exception.ApiException;
import com.skillbridge.skillbridge_api.repository.LearningGoalRepository;
import com.skillbridge.skillbridge_api.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GoalService {

    private final LearningGoalRepository goalRepository;
    private final UserRepository userRepository;
    private final ExchangeAccessService access;

    public GoalService(LearningGoalRepository goalRepository, UserRepository userRepository,
                       ExchangeAccessService access) {
        this.goalRepository = goalRepository;
        this.userRepository = userRepository;
        this.access = access;
    }

    @Transactional
    public GoalResponse create(Long meId, Long exchangeId, GoalRequest req) {
        Exchange exchange = access.requireParticipant(meId, exchangeId);
        access.requireActive(exchange);

        LearningGoal goal = new LearningGoal();
        goal.setExchange(exchange);
        goal.setUser(userRepository.findById(meId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found")));
        apply(goal, req);
        return GoalResponse.from(goalRepository.save(goal));
    }

    @Transactional
    public GoalResponse update(Long meId, Long goalId, GoalRequest req) {
        LearningGoal goal = loadOwnGoalOfActiveExchange(meId, goalId);
        apply(goal, req);
        if (req.getStatus() != null) goal.setStatus(req.getStatus());
        return GoalResponse.from(goal);
    }

    @Transactional
    public void delete(Long meId, Long goalId) {
        goalRepository.delete(loadOwnGoalOfActiveExchange(meId, goalId));
    }

    private LearningGoal loadOwnGoalOfActiveExchange(Long meId, Long goalId) {
        LearningGoal goal = goalRepository.findById(goalId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Goal not found"));
        Exchange exchange = access.requireParticipant(meId, goal.getExchange().getId());
        access.requireActive(exchange);
        if (!goal.getUser().getId().equals(meId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You can only change your own goals");
        }
        return goal;
    }

    private void apply(LearningGoal goal, GoalRequest req) {
        goal.setTitle(req.getTitle().trim());
        goal.setDescription(req.getDescription() == null || req.getDescription().isBlank()
                ? null : req.getDescription().trim());
        goal.setTargetDate(req.getTargetDate());
        if (goal.getStatus() == null) goal.setStatus(GoalStatus.PENDING);
    }
}
