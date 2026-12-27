package com.skillbridge.skillbridge_api.controller;

import com.skillbridge.skillbridge_api.dto.AnswerRequest;
import com.skillbridge.skillbridge_api.dto.AnswerResponse;
import com.skillbridge.skillbridge_api.dto.QuestionDetailResponse;
import com.skillbridge.skillbridge_api.dto.QuestionRequest;
import com.skillbridge.skillbridge_api.dto.QuestionSummaryResponse;
import com.skillbridge.skillbridge_api.service.AnswerService;
import com.skillbridge.skillbridge_api.service.QuestionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/questions")
public class QuestionController {

    private final QuestionService questionService;
    private final AnswerService answerService;

    public QuestionController(QuestionService questionService, AnswerService answerService) {
        this.questionService = questionService;
        this.answerService = answerService;
    }

    @GetMapping
    public List<QuestionSummaryResponse> list(@RequestParam(required = false) Long skillId) {
        return questionService.list(skillId);
    }

    @GetMapping("/{id}")
    public QuestionDetailResponse get(@AuthenticationPrincipal Long userId, @PathVariable Long id) {
        return questionService.get(userId, id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public QuestionDetailResponse create(@AuthenticationPrincipal Long userId, @Valid @RequestBody QuestionRequest req) {
        return questionService.create(userId, req);
    }

    @PutMapping("/{id}")
    public QuestionDetailResponse update(@AuthenticationPrincipal Long userId, @PathVariable Long id,
                                         @Valid @RequestBody QuestionRequest req) {
        return questionService.update(userId, id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal Long userId, @PathVariable Long id) {
        questionService.delete(userId, id);
    }

    @PostMapping("/{id}/answers")
    @ResponseStatus(HttpStatus.CREATED)
    public AnswerResponse answer(@AuthenticationPrincipal Long userId, @PathVariable Long id,
                                 @Valid @RequestBody AnswerRequest req) {
        return answerService.create(userId, id, req);
    }
}
