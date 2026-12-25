package com.skillbridge.skillbridge_api.service;

import com.skillbridge.skillbridge_api.dto.SessionRequest;
import com.skillbridge.skillbridge_api.dto.SessionResponse;
import com.skillbridge.skillbridge_api.dto.SessionStatusRequest;
import com.skillbridge.skillbridge_api.dto.UpcomingSessionResponse;
import com.skillbridge.skillbridge_api.entity.Exchange;
import com.skillbridge.skillbridge_api.entity.ExchangeRequest;
import com.skillbridge.skillbridge_api.entity.Session;
import com.skillbridge.skillbridge_api.entity.Skill;
import com.skillbridge.skillbridge_api.enums.ExchangeStatus;
import com.skillbridge.skillbridge_api.enums.SessionStatus;
import com.skillbridge.skillbridge_api.exception.ApiException;
import com.skillbridge.skillbridge_api.repository.SessionRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SessionService {

    private final SessionRepository sessionRepository;
    private final ExchangeAccessService access;

    public SessionService(SessionRepository sessionRepository, ExchangeAccessService access) {
        this.sessionRepository = sessionRepository;
        this.access = access;
    }

    private static final int UPCOMING_LIMIT = 5;

    @Transactional(readOnly = true)
    public List<UpcomingSessionResponse> listUpcoming(Long meId, LocalDateTime after) {
        return sessionRepository.findUpcoming(meId, SessionStatus.SCHEDULED, ExchangeStatus.ACTIVE,
                        after == null ? LocalDateTime.now() : after, PageRequest.of(0, UPCOMING_LIMIT))
                .stream().map(s -> UpcomingSessionResponse.from(s, meId)).toList();
    }

    @Transactional
    public SessionResponse create(Long meId, Long exchangeId, SessionRequest req) {
        Exchange exchange = access.requireParticipant(meId, exchangeId);
        access.requireActive(exchange);
        Session session = new Session();
        session.setExchange(exchange);
        apply(session, req);
        return SessionResponse.from(sessionRepository.save(session));
    }

    @Transactional
    public SessionResponse update(Long meId, Long sessionId, SessionRequest req) {
        Session session = loadSessionOfActiveExchange(meId, sessionId);
        requireScheduled(session);
        apply(session, req);
        return SessionResponse.from(session);
    }

    @Transactional
    public SessionResponse changeStatus(Long meId, Long sessionId, SessionStatusRequest req) {
        Session session = loadSessionOfActiveExchange(meId, sessionId);
        requireScheduled(session);
        if (req.getStatus() == SessionStatus.SCHEDULED) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Status must be DONE or CANCELLED");
        }
        session.setStatus(req.getStatus());
        return SessionResponse.from(session);
    }

    private Session loadSessionOfActiveExchange(Long meId, Long sessionId) {
        Session session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Session not found"));
        Exchange exchange = access.requireParticipant(meId, session.getExchange().getId());
        access.requireActive(exchange);
        return session;
    }

    private void requireScheduled(Session session) {
        if (session.getStatus() != SessionStatus.SCHEDULED) {
            throw new ApiException(HttpStatus.CONFLICT, "This session is already " + session.getStatus().name().toLowerCase());
        }
    }

    private void apply(Session session, SessionRequest req) {
        session.setTopic(req.getTopic().trim());
        session.setDescription(blankToNull(req.getDescription()));
        session.setScheduledAt(req.getScheduledAt());
        session.setDurationMinutes(req.getDurationMinutes());
        session.setMeetingLink(blankToNull(req.getMeetingLink()));
        session.setSkill(resolveSkill(session.getExchange().getRequest(), req.getSkillId()));
    }

    private Skill resolveSkill(ExchangeRequest request, Long skillId) {
        if (skillId == null) return null;
        if (skillId.equals(request.getOfferedSkill().getId())) return request.getOfferedSkill();
        if (skillId.equals(request.getWantedSkill().getId())) return request.getWantedSkill();
        throw new ApiException(HttpStatus.BAD_REQUEST, "Choose one of the two skills of this exchange");
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
