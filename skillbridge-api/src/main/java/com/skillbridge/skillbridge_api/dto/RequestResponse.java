package com.skillbridge.skillbridge_api.dto;

import com.skillbridge.skillbridge_api.entity.ExchangeRequest;
import com.skillbridge.skillbridge_api.enums.RequestStatus;

import java.time.LocalDateTime;

public record RequestResponse(
        Long id,
        UserSummary sender,
        UserSummary receiver,
        SkillResponse offeredSkill,
        SkillResponse wantedSkill,
        String message,
        RequestStatus status,
        LocalDateTime createdAt,
        Long exchangeId) {

    public static RequestResponse from(ExchangeRequest r, Long exchangeId) {
        return new RequestResponse(r.getId(), UserSummary.from(r.getSender()), UserSummary.from(r.getReceiver()),
                SkillResponse.from(r.getOfferedSkill()), SkillResponse.from(r.getWantedSkill()),
                r.getMessage(), r.getStatus(), r.getCreatedAt(), exchangeId);
    }
}
