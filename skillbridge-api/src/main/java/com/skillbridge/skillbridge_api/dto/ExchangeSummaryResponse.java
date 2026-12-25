package com.skillbridge.skillbridge_api.dto;

import com.skillbridge.skillbridge_api.entity.Exchange;
import com.skillbridge.skillbridge_api.entity.ExchangeRequest;
import com.skillbridge.skillbridge_api.enums.ExchangeStatus;

import java.time.LocalDate;

public record ExchangeSummaryResponse(
        Long id,
        ExchangeStatus status,
        LocalDate startDate,
        LocalDate endDate,
        UserSummary partner,
        SkillResponse iTeach,
        SkillResponse iLearn,
        ProgressResponse progress) {

    public static ExchangeSummaryResponse from(Exchange e, Long meId, ProgressResponse progress) {
        ExchangeRequest r = e.getRequest();
        boolean iAmSender = r.getSender().getId().equals(meId);
        return new ExchangeSummaryResponse(
                e.getId(), e.getStatus(), e.getStartDate(), e.getEndDate(),
                UserSummary.from(iAmSender ? r.getReceiver() : r.getSender()),
                SkillResponse.from(iAmSender ? r.getOfferedSkill() : r.getWantedSkill()),
                SkillResponse.from(iAmSender ? r.getWantedSkill() : r.getOfferedSkill()),
                progress);
    }
}
