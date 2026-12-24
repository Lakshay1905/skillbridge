package com.skillbridge.skillbridge_api.service;

import com.skillbridge.skillbridge_api.dto.ExchangeSummaryResponse;
import com.skillbridge.skillbridge_api.repository.ExchangeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ExchangeService {

    private final ExchangeRepository exchangeRepository;

    public ExchangeService(ExchangeRepository exchangeRepository) {
        this.exchangeRepository = exchangeRepository;
    }

    @Transactional(readOnly = true)
    public List<ExchangeSummaryResponse> listMine(Long meId) {
        return exchangeRepository.findAllOfUser(meId).stream()
                .map(e -> ExchangeSummaryResponse.from(e, meId))
                .toList();
    }
}
