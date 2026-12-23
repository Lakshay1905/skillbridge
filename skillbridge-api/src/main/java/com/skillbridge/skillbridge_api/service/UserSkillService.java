package com.skillbridge.skillbridge_api.service;

import com.skillbridge.skillbridge_api.dto.UserSkillRequest;
import com.skillbridge.skillbridge_api.dto.UserSkillResponse;
import com.skillbridge.skillbridge_api.entity.Skill;
import com.skillbridge.skillbridge_api.entity.UserSkill;
import com.skillbridge.skillbridge_api.exception.ApiException;
import com.skillbridge.skillbridge_api.repository.SkillRepository;
import com.skillbridge.skillbridge_api.repository.UserRepository;
import com.skillbridge.skillbridge_api.repository.UserSkillRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserSkillService {

    private final UserSkillRepository userSkillRepository;
    private final SkillRepository skillRepository;
    private final UserRepository userRepository;

    public UserSkillService(UserSkillRepository userSkillRepository, SkillRepository skillRepository,
                            UserRepository userRepository) {
        this.userSkillRepository = userSkillRepository;
        this.skillRepository = skillRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<UserSkillResponse> listMine(Long userId) {
        return userSkillRepository.findByUserIdWithSkill(userId).stream().map(UserSkillResponse::from).toList();
    }

    @Transactional
    public UserSkillResponse add(Long userId, UserSkillRequest req) {
        Skill skill = skillRepository.findById(req.getSkillId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Skill not found"));
        if (userSkillRepository.existsByUserIdAndSkillId(userId, skill.getId())) {
            throw new ApiException(HttpStatus.CONFLICT, "This skill is already in your offered or wanted list");
        }
        UserSkill us = new UserSkill();
        us.setUser(userRepository.getReferenceById(userId));
        us.setSkill(skill);
        us.setType(req.getType());
        us.setProficiency(req.getProficiency());
        return UserSkillResponse.from(userSkillRepository.save(us));
    }

    @Transactional
    public void remove(Long userId, Long userSkillId) {
        UserSkill us = userSkillRepository.findById(userSkillId)
                .filter(found -> found.getUser().getId().equals(userId))
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Skill entry not found"));
        userSkillRepository.delete(us);
    }
}
