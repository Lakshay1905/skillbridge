package com.skillbridge.skillbridge_api.controller;

import com.skillbridge.skillbridge_api.dto.UserSkillRequest;
import com.skillbridge.skillbridge_api.dto.UserSkillResponse;
import com.skillbridge.skillbridge_api.service.UserSkillService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users/me/skills")
public class UserSkillController {

    private final UserSkillService userSkillService;

    public UserSkillController(UserSkillService userSkillService) {
        this.userSkillService = userSkillService;
    }

    @GetMapping
    public List<UserSkillResponse> list(@AuthenticationPrincipal Long userId) {
        return userSkillService.listMine(userId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserSkillResponse add(@AuthenticationPrincipal Long userId, @Valid @RequestBody UserSkillRequest req) {
        return userSkillService.add(userId, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@AuthenticationPrincipal Long userId, @PathVariable Long id) {
        userSkillService.remove(userId, id);
    }
}
