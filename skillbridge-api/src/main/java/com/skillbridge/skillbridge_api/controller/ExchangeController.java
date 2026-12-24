package com.skillbridge.skillbridge_api.controller;

import com.skillbridge.skillbridge_api.dto.ExchangeSummaryResponse;
import com.skillbridge.skillbridge_api.service.ExchangeService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/exchanges")
public class ExchangeController {

    private final ExchangeService exchangeService;

    public ExchangeController(ExchangeService exchangeService) {
        this.exchangeService = exchangeService;
    }

    @GetMapping
    public List<ExchangeSummaryResponse> mine(@AuthenticationPrincipal Long userId) {
        return exchangeService.listMine(userId);
    }

}
