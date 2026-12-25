package com.skillbridge.skillbridge_api.controller;

import com.skillbridge.skillbridge_api.dto.GoalRequest;
import com.skillbridge.skillbridge_api.dto.GoalResponse;
import com.skillbridge.skillbridge_api.service.GoalService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class GoalController {

    private final GoalService goalService;

    public GoalController(GoalService goalService) {
        this.goalService = goalService;
    }

    @PostMapping("/exchanges/{exchangeId}/goals")
    @ResponseStatus(HttpStatus.CREATED)
    public GoalResponse create(@AuthenticationPrincipal Long userId, @PathVariable Long exchangeId,
                               @Valid @RequestBody GoalRequest req) {
        return goalService.create(userId, exchangeId, req);
    }

    @PutMapping("/goals/{id}")
    public GoalResponse update(@AuthenticationPrincipal Long userId, @PathVariable Long id,
                               @Valid @RequestBody GoalRequest req) {
        return goalService.update(userId, id, req);
    }

    @DeleteMapping("/goals/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal Long userId, @PathVariable Long id) {
        goalService.delete(userId, id);
    }
}
