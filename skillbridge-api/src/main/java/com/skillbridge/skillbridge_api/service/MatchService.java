package com.skillbridge.skillbridge_api.service;

import com.skillbridge.skillbridge_api.dto.MatchResponse;
import com.skillbridge.skillbridge_api.dto.MatchSkillResponse;
import com.skillbridge.skillbridge_api.entity.Skill;
import com.skillbridge.skillbridge_api.entity.User;
import com.skillbridge.skillbridge_api.entity.UserSkill;
import com.skillbridge.skillbridge_api.enums.ProficiencyLevel;
import com.skillbridge.skillbridge_api.enums.SkillType;
import com.skillbridge.skillbridge_api.repository.UserRepository;
import com.skillbridge.skillbridge_api.repository.UserSkillRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class MatchService {

    private static final int MAX_RESULTS = 20;

    private final UserRepository userRepository;
    private final UserSkillRepository userSkillRepository;

    public MatchService(UserRepository userRepository, UserSkillRepository userSkillRepository) {
        this.userRepository = userRepository;
        this.userSkillRepository = userSkillRepository;
    }

    @Transactional(readOnly = true)
    public List<MatchResponse> findMatches(Long meId) {
        Map<Long, Skill> mySkillById = new HashMap<>();
        Set<Long> myOffered = new HashSet<>();
        Set<Long> myWanted = new HashSet<>();
        Map<Long, ProficiencyLevel> myLevel = new HashMap<>();
        for (UserSkill us : userSkillRepository.findByUserIdWithSkill(meId)) {
            mySkillById.put(us.getSkill().getId(), us.getSkill());
            (us.getType() == SkillType.OFFERED ? myOffered : myWanted).add(us.getSkill().getId());
            if (us.getType() == SkillType.OFFERED) myLevel.put(us.getSkill().getId(), us.getProficiency());
        }
        if (myOffered.isEmpty() || myWanted.isEmpty()) return List.of();

        List<User> candidates = userRepository.findMatchCandidates(
                meId, SkillType.OFFERED, SkillType.WANTED, myWanted, myOffered);

        if (candidates.isEmpty()) return List.of();

        List<Long> ids = candidates.stream().map(User::getId).toList();

        Map<Long, List<UserSkill>> skillsByUser = userSkillRepository.findByUserIdInWithSkill(ids).stream()
                .collect(Collectors.groupingBy(us -> us.getUser().getId()));

        List<MatchResponse> result = new ArrayList<>();
        for (User candidate : candidates) {
            List<UserSkill> theirSkills = skillsByUser.getOrDefault(candidate.getId(), List.of());
            Set<Long> theirOffered = new HashSet<>();
            Set<Long> theirWanted = new HashSet<>();
            Map<Long, Skill> theirSkillById = new HashMap<>();
            Map<Long, ProficiencyLevel> theirLevel = new HashMap<>();
            for (UserSkill us : theirSkills) {
                theirSkillById.put(us.getSkill().getId(), us.getSkill());
                if (us.getType() == SkillType.OFFERED) theirLevel.put(us.getSkill().getId(), us.getProficiency());
                (us.getType() == SkillType.OFFERED ? theirOffered : theirWanted).add(us.getSkill().getId());
            }

            int score = MatchScorer.score(myOffered, myWanted, theirOffered, theirWanted);

            result.add(new MatchResponse(
                    candidate.getId(), candidate.getName(), candidate.getCity(), candidate.getBio(),
                    score,
                    intersect(myWanted, theirOffered, theirSkillById, theirLevel),
                    intersect(theirWanted, myOffered, mySkillById, myLevel)));
        }

        result.sort(Comparator.comparingInt(MatchResponse::score).reversed()
                .thenComparing(MatchResponse::name)
                .thenComparing(MatchResponse::userId));
        return result.size() > MAX_RESULTS ? result.subList(0, MAX_RESULTS) : result;
    }

    private List<MatchSkillResponse> intersect(Set<Long> a, Set<Long> b, Map<Long, Skill> skillById,
                                               Map<Long, ProficiencyLevel> levelBySkill) {
        return a.stream().filter(b::contains)
                .filter(id -> skillById.get(id) != null)
                .map(id -> new MatchSkillResponse(id, skillById.get(id).getName(), levelBySkill.get(id)))
                .sorted(Comparator.comparing(MatchSkillResponse::name))
                .toList();
    }
}
