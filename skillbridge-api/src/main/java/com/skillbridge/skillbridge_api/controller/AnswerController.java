package com.skillbridge.skillbridge_api.controller;

import com.skillbridge.skillbridge_api.dto.AnswerRequest;
import com.skillbridge.skillbridge_api.dto.AnswerResponse;
import com.skillbridge.skillbridge_api.service.AnswerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/answers")
public class AnswerController {

    private final AnswerService answerService;

    public AnswerController(AnswerService answerService) {
        this.answerService = answerService;
    }

    @PutMapping("/{id}")
    public AnswerResponse update(@AuthenticationPrincipal Long userId, @PathVariable Long id,
                                 @Valid @RequestBody AnswerRequest req) {
        return answerService.update(userId, id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal Long userId, @PathVariable Long id) {
        answerService.delete(userId, id);
    }

    @PostMapping("/{id}/vote")
    public AnswerResponse vote(@AuthenticationPrincipal Long userId, @PathVariable Long id) {
        return answerService.vote(userId, id);
    }

    @DeleteMapping("/{id}/vote")
    public AnswerResponse unvote(@AuthenticationPrincipal Long userId, @PathVariable Long id) {
        return answerService.unvote(userId, id);
    }

    @PutMapping("/{id}/accept")
    public AnswerResponse accept(@AuthenticationPrincipal Long userId, @PathVariable Long id) {
        return answerService.accept(userId, id);
    }

    @DeleteMapping("/{id}/accept")
    public AnswerResponse unaccept(@AuthenticationPrincipal Long userId, @PathVariable Long id) {
        return answerService.unaccept(userId, id);
    }
}
