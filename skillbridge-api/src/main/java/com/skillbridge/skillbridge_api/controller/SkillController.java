package com.skillbridge.skillbridge_api.controller;

import com.skillbridge.skillbridge_api.dto.SkillRequest;
import com.skillbridge.skillbridge_api.dto.SkillResponse;
import com.skillbridge.skillbridge_api.service.SkillService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/skills")
public class SkillController {

    private final SkillService skillService;

    public SkillController(SkillService skillService) {
        this.skillService = skillService;
    }

    @GetMapping
    public List<SkillResponse> list() {
        return skillService.listAll();
    }

    @PostMapping
    public SkillResponse create(@Valid @RequestBody SkillRequest req) {
        return skillService.create(req);
    }
}
