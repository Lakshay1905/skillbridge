package com.skillbridge.skillbridge_api.dto;

import com.skillbridge.skillbridge_api.entity.Session;

import java.time.LocalDateTime;

public record UpcomingSessionResponse(Long id, String topic, LocalDateTime scheduledAt, int durationMinutes,
                                      String meetingLink, Long exchangeId, UserSummary partner,
                                      SkillResponse skill, UserSummary teacher) {

    public static UpcomingSessionResponse from(Session s, Long meId) {
        var request = s.getExchange().getRequest();
        boolean iAmSender = request.getSender().getId().equals(meId);
        return new UpcomingSessionResponse(s.getId(), s.getTopic(), s.getScheduledAt(), s.getDurationMinutes(),
                s.getMeetingLink(), s.getExchange().getId(),
                UserSummary.from(iAmSender ? request.getReceiver() : request.getSender()),
                s.getSkill() == null ? null : SkillResponse.from(s.getSkill()), SessionResponse.teacherOf(s));
    }
}
