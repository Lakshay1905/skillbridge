package com.skillbridge.skillbridge_api.service;

import com.skillbridge.skillbridge_api.entity.Exchange;
import com.skillbridge.skillbridge_api.enums.ExchangeStatus;
import com.skillbridge.skillbridge_api.exception.ApiException;
import com.skillbridge.skillbridge_api.repository.ExchangeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class ExchangeAccessService {

    private final ExchangeRepository exchangeRepository;

    public ExchangeAccessService(ExchangeRepository exchangeRepository) {
        this.exchangeRepository = exchangeRepository;
    }

    public Exchange requireParticipant(Long userId, Long exchangeId) {
        Exchange exchange = exchangeRepository.findDetailById(exchangeId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Exchange not found"));
        boolean participant = exchange.getRequest().getSender().getId().equals(userId)
                || exchange.getRequest().getReceiver().getId().equals(userId);
        if (!participant) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Exchange not found");
        }
        return exchange;
    }

    public void requireActive(Exchange exchange) {
        if (exchange.getStatus() != ExchangeStatus.ACTIVE) {
            throw new ApiException(HttpStatus.CONFLICT, "This exchange is completed and can no longer be changed");
        }
    }
}
