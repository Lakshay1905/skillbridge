package com.skillbridge.skillbridge_api.service;

import com.skillbridge.skillbridge_api.dto.SkillRequest;
import com.skillbridge.skillbridge_api.dto.SkillResponse;
import com.skillbridge.skillbridge_api.entity.Skill;
import com.skillbridge.skillbridge_api.repository.SkillRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SkillService {

    private final SkillRepository skillRepository;

    public SkillService(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    @Transactional(readOnly = true)
    public List<SkillResponse> listAll() {
        return skillRepository.findAllByOrderByNameAsc().stream().map(SkillResponse::from).toList();
    }

    @Transactional
    public SkillResponse create(SkillRequest req) {
        String name = req.getName().trim();
        Skill skill = skillRepository.findByNameIgnoreCase(name).orElseGet(() -> {
            Skill s = new Skill();
            s.setName(name);
            s.setCategory(blankToNull(req.getCategory()));
            s.setDescription(blankToNull(req.getDescription()));
            return skillRepository.save(s);
        });
        return SkillResponse.from(skill);
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
