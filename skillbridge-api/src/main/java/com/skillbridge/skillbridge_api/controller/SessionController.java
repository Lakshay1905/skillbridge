package com.skillbridge.skillbridge_api.controller;

import com.skillbridge.skillbridge_api.dto.SessionRequest;
import com.skillbridge.skillbridge_api.dto.SessionResponse;
import com.skillbridge.skillbridge_api.dto.SessionStatusRequest;
import com.skillbridge.skillbridge_api.dto.UpcomingSessionResponse;
import com.skillbridge.skillbridge_api.service.SessionService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api")
public class SessionController {

    private final SessionService sessionService;

    public SessionController(SessionService sessionService) {
        this.sessionService = sessionService;
    }

    @GetMapping("/sessions/upcoming")
    public List<UpcomingSessionResponse> upcoming(
            @AuthenticationPrincipal Long userId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime after) {
        return sessionService.listUpcoming(userId, after);
    }

    @PostMapping("/exchanges/{exchangeId}/sessions")
    @ResponseStatus(HttpStatus.CREATED)
    public SessionResponse create(@AuthenticationPrincipal Long userId, @PathVariable Long exchangeId,
                                  @Valid @RequestBody SessionRequest req) {
        return sessionService.create(userId, exchangeId, req);
    }

    @PutMapping("/sessions/{id}")
    public SessionResponse update(@AuthenticationPrincipal Long userId, @PathVariable Long id,
                                  @Valid @RequestBody SessionRequest req) {
        return sessionService.update(userId, id, req);
    }

    @PutMapping("/sessions/{id}/status")
    public SessionResponse changeStatus(@AuthenticationPrincipal Long userId, @PathVariable Long id,
                                        @Valid @RequestBody SessionStatusRequest req) {
        return sessionService.changeStatus(userId, id, req);
    }
}
