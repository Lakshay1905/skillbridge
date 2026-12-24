package com.skillbridge.skillbridge_api.controller;

import com.skillbridge.skillbridge_api.dto.RequestResponse;
import com.skillbridge.skillbridge_api.dto.SendRequestRequest;
import com.skillbridge.skillbridge_api.service.RequestService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/requests")
public class RequestController {

    private final RequestService requestService;

    public RequestController(RequestService requestService) {
        this.requestService = requestService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RequestResponse send(@AuthenticationPrincipal Long userId, @Valid @RequestBody SendRequestRequest req) {
        return requestService.send(userId, req);
    }

    @GetMapping("/inbox")
    public List<RequestResponse> inbox(@AuthenticationPrincipal Long userId) {
        return requestService.inbox(userId);
    }

    @GetMapping("/outbox")
    public List<RequestResponse> outbox(@AuthenticationPrincipal Long userId) {
        return requestService.outbox(userId);
    }

    @PutMapping("/{id}/accept")
    public RequestResponse accept(@AuthenticationPrincipal Long userId, @PathVariable Long id) {
        return requestService.accept(userId, id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void withdraw(@AuthenticationPrincipal Long userId, @PathVariable Long id) {
        requestService.withdraw(userId, id);
    }

    @PutMapping("/{id}/reject")
    public RequestResponse reject(@AuthenticationPrincipal Long userId, @PathVariable Long id) {
        return requestService.reject(userId, id);
    }
}
