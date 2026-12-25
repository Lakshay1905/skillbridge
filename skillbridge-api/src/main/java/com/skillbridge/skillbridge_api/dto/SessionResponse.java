package com.skillbridge.skillbridge_api.dto;

import com.skillbridge.skillbridge_api.entity.ExchangeRequest;
import com.skillbridge.skillbridge_api.entity.Session;
import com.skillbridge.skillbridge_api.enums.SessionStatus;

import java.time.LocalDateTime;

public record SessionResponse(Long id, String topic, String description, LocalDateTime scheduledAt,
                              int durationMinutes, String meetingLink, SessionStatus status,
                              SkillResponse skill, UserSummary teacher) {

    public static SessionResponse from(Session s) {
        return new SessionResponse(s.getId(), s.getTopic(), s.getDescription(), s.getScheduledAt(),
                s.getDurationMinutes(), s.getMeetingLink(), s.getStatus(),
                s.getSkill() == null ? null : SkillResponse.from(s.getSkill()), teacherOf(s));
    }

    static UserSummary teacherOf(Session s) {
        if (s.getSkill() == null) return null;
        ExchangeRequest r = s.getExchange().getRequest();
        boolean offeredBySender = s.getSkill().getId().equals(r.getOfferedSkill().getId());
        return UserSummary.from(offeredBySender ? r.getSender() : r.getReceiver());
    }
}
