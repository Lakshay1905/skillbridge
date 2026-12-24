package com.skillbridge.skillbridge_api.controller;

import com.skillbridge.skillbridge_api.dto.MatchResponse;
import com.skillbridge.skillbridge_api.service.MatchService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/matches")
public class MatchController {

    private final MatchService matchService;

    public MatchController(MatchService matchService) {
        this.matchService = matchService;
    }

    @GetMapping
    public List<MatchResponse> matches(@AuthenticationPrincipal Long userId) {
        return matchService.findMatches(userId);
    }
}
