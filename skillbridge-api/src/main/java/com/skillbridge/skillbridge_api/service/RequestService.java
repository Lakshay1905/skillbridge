package com.skillbridge.skillbridge_api.service;

import com.skillbridge.skillbridge_api.dto.RequestResponse;
import com.skillbridge.skillbridge_api.dto.SendRequestRequest;
import com.skillbridge.skillbridge_api.entity.Exchange;
import com.skillbridge.skillbridge_api.entity.ExchangeRequest;
import com.skillbridge.skillbridge_api.entity.Skill;
import com.skillbridge.skillbridge_api.entity.User;
import com.skillbridge.skillbridge_api.enums.ExchangeStatus;
import com.skillbridge.skillbridge_api.enums.RequestStatus;
import com.skillbridge.skillbridge_api.enums.SkillType;
import com.skillbridge.skillbridge_api.exception.ApiException;
import com.skillbridge.skillbridge_api.repository.ExchangeRepository;
import com.skillbridge.skillbridge_api.repository.ExchangeRequestRepository;
import com.skillbridge.skillbridge_api.repository.SkillRepository;
import com.skillbridge.skillbridge_api.repository.UserRepository;
import com.skillbridge.skillbridge_api.repository.UserSkillRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class RequestService {

    private final ExchangeRequestRepository requestRepository;
    private final ExchangeRepository exchangeRepository;
    private final UserRepository userRepository;
    private final SkillRepository skillRepository;
    private final UserSkillRepository userSkillRepository;

    public RequestService(ExchangeRequestRepository requestRepository, ExchangeRepository exchangeRepository,
                          UserRepository userRepository, SkillRepository skillRepository,
                          UserSkillRepository userSkillRepository) {
        this.requestRepository = requestRepository;
        this.exchangeRepository = exchangeRepository;
        this.userRepository = userRepository;
        this.skillRepository = skillRepository;
        this.userSkillRepository = userSkillRepository;
    }

    @Transactional
    public RequestResponse send(Long meId, SendRequestRequest req) {
        if (meId.equals(req.getReceiverId())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "You cannot send a request to yourself");
        }
        User me = userRepository.findById(meId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
        User receiver = userRepository.findById(req.getReceiverId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
        Skill offered = skillRepository.findById(req.getOfferedSkillId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Skill not found"));
        Skill wanted = skillRepository.findById(req.getWantedSkillId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Skill not found"));

        if (!userSkillRepository.existsByUserIdAndSkillIdAndType(meId, offered.getId(), SkillType.OFFERED)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "You can only offer a skill from your own offered list");
        }
        if (!userSkillRepository.existsByUserIdAndSkillIdAndType(receiver.getId(), wanted.getId(), SkillType.OFFERED)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, receiver.getName() + " does not offer " + wanted.getName());
        }

        if (requestRepository.countBetween(RequestStatus.PENDING, meId, receiver.getId()) > 0) {
            throw new ApiException(HttpStatus.CONFLICT, "There is already a pending request between you and this user");
        }
        if (exchangeRepository.countBetween(ExchangeStatus.ACTIVE, meId, receiver.getId()) > 0) {
            throw new ApiException(HttpStatus.CONFLICT, "You already have an active exchange with this user");
        }

        ExchangeRequest request = new ExchangeRequest();
        request.setSender(me);
        request.setReceiver(receiver);
        request.setOfferedSkill(offered);
        request.setWantedSkill(wanted);
        request.setMessage(req.getMessage() == null || req.getMessage().isBlank() ? null : req.getMessage().trim());
        return RequestResponse.from(requestRepository.save(request), null);
    }

    @Transactional(readOnly = true)
    public List<RequestResponse> inbox(Long meId) {
        return toResponses(requestRepository.findInbox(meId));
    }

    @Transactional(readOnly = true)
    public List<RequestResponse> outbox(Long meId) {
        return toResponses(requestRepository.findOutbox(meId));
    }

    @Transactional
    public RequestResponse accept(Long meId, Long requestId) {
        ExchangeRequest request = loadPendingRequestOfReceiver(meId, requestId);
        request.setStatus(RequestStatus.ACCEPTED);

        Exchange exchange = new Exchange();
        exchange.setRequest(request);
        exchange.setStatus(ExchangeStatus.ACTIVE);
        exchange.setStartDate(LocalDate.now());
        exchange = exchangeRepository.save(exchange);

        return RequestResponse.from(request, exchange.getId());
    }

    @Transactional
    public RequestResponse reject(Long meId, Long requestId) {
        ExchangeRequest request = loadPendingRequestOfReceiver(meId, requestId);
        request.setStatus(RequestStatus.REJECTED);
        return RequestResponse.from(request, null);
    }

    @Transactional
    public void withdraw(Long meId, Long requestId) {
        ExchangeRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Request not found"));
        if (!request.getSender().getId().equals(meId)) {
            if (request.getReceiver().getId().equals(meId)) {
                throw new ApiException(HttpStatus.FORBIDDEN, "Only the person who sent the request can withdraw it");
            }
            throw new ApiException(HttpStatus.NOT_FOUND, "Request not found");
        }
        if (request.getStatus() != RequestStatus.PENDING) {
            throw new ApiException(HttpStatus.CONFLICT, "Only a pending request can be withdrawn");
        }
        requestRepository.delete(request);
    }

    private ExchangeRequest loadPendingRequestOfReceiver(Long meId, Long requestId) {
        ExchangeRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Request not found"));
        boolean involved = request.getReceiver().getId().equals(meId) || request.getSender().getId().equals(meId);
        if (!involved) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Request not found");
        }
        if (!request.getReceiver().getId().equals(meId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Only the person who received the request can decide");
        }
        if (request.getStatus() != RequestStatus.PENDING) {
            throw new ApiException(HttpStatus.CONFLICT, "This request has already been " + request.getStatus().name().toLowerCase());
        }
        return request;
    }

    private List<RequestResponse> toResponses(List<ExchangeRequest> requests) {
        Map<Long, Long> exchangeByRequest = new HashMap<>();
        if (!requests.isEmpty()) {
            exchangeRepository.findByRequestIds(requests.stream().map(ExchangeRequest::getId).toList())
                    .forEach(e -> exchangeByRequest.put(e.getRequest().getId(), e.getId()));
        }
        return requests.stream().map(r -> RequestResponse.from(r, exchangeByRequest.get(r.getId()))).toList();
    }
}
