package com.skillbridge.skillbridge_api.service;

import com.skillbridge.skillbridge_api.dto.ProgressResponse;
import com.skillbridge.skillbridge_api.enums.GoalStatus;
import com.skillbridge.skillbridge_api.enums.SessionStatus;
import com.skillbridge.skillbridge_api.repository.LearningGoalRepository;
import com.skillbridge.skillbridge_api.repository.SessionRepository;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ProgressService {

    private final LearningGoalRepository goalRepository;
    private final SessionRepository sessionRepository;

    public ProgressService(LearningGoalRepository goalRepository, SessionRepository sessionRepository) {
        this.goalRepository = goalRepository;
        this.sessionRepository = sessionRepository;
    }

    public Map<Long, ProgressResponse> forExchanges(Collection<Long> exchangeIds) {
        Map<Long, int[]> counts = new HashMap<>();
        if (exchangeIds.isEmpty()) return Map.of();

        for (Object[] row : goalRepository.countByExchangeAndStatus(exchangeIds)) {
            int[] c = counts.computeIfAbsent((Long) row[0], k -> new int[4]);
            int n = ((Number) row[2]).intValue();
            c[1] += n;
            if (row[1] == GoalStatus.DONE) c[0] += n;
        }
        for (Object[] row : sessionRepository.countByExchangeAndStatus(exchangeIds)) {
            int[] c = counts.computeIfAbsent((Long) row[0], k -> new int[4]);
            int n = ((Number) row[2]).intValue();
            c[3] += n;
            if (row[1] == SessionStatus.DONE) c[2] += n;
        }
        Map<Long, ProgressResponse> result = new HashMap<>();
        counts.forEach((id, c) -> result.put(id, new ProgressResponse(c[0], c[1], c[2], c[3])));
        return result;
    }

    public ProgressResponse forExchange(Long exchangeId) {
        return forExchanges(List.of(exchangeId)).getOrDefault(exchangeId, empty());
    }

    public static ProgressResponse empty() {
        return new ProgressResponse(0, 0, 0, 0);
    }
}
