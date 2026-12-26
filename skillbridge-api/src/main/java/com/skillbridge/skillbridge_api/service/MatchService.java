package com.skillbridge.skillbridge_api.service;

import com.skillbridge.skillbridge_api.dto.MatchResponse;
import com.skillbridge.skillbridge_api.dto.MatchSkillResponse;
import com.skillbridge.skillbridge_api.entity.Skill;
import com.skillbridge.skillbridge_api.entity.User;
import com.skillbridge.skillbridge_api.entity.UserSkill;
import com.skillbridge.skillbridge_api.enums.ExchangeStatus;
import com.skillbridge.skillbridge_api.enums.MatchRelation;
import com.skillbridge.skillbridge_api.enums.ProficiencyLevel;
import com.skillbridge.skillbridge_api.enums.RequestStatus;
import com.skillbridge.skillbridge_api.enums.SkillType;
import com.skillbridge.skillbridge_api.repository.ExchangeRepository;
import com.skillbridge.skillbridge_api.repository.ExchangeRequestRepository;
import com.skillbridge.skillbridge_api.repository.ReviewRepository;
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
    private final ReviewRepository reviewRepository;
    private final ExchangeRequestRepository requestRepository;
    private final ExchangeRepository exchangeRepository;

    public MatchService(UserRepository userRepository, UserSkillRepository userSkillRepository,
                        ReviewRepository reviewRepository, ExchangeRequestRepository requestRepository,
                        ExchangeRepository exchangeRepository) {
        this.userRepository = userRepository;
        this.userSkillRepository = userSkillRepository;
        this.reviewRepository = reviewRepository;
        this.requestRepository = requestRepository;
        this.exchangeRepository = exchangeRepository;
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

        Set<Long> hidden = counterparts(exchangeRepository.findPairsByStatusInvolving(ExchangeStatus.ACTIVE, meId), meId);
        candidates = candidates.stream().filter(u -> !hidden.contains(u.getId())).toList();
        if (candidates.isEmpty()) return List.of();

        List<Long> ids = candidates.stream().map(User::getId).toList();

        Map<Long, List<UserSkill>> skillsByUser = userSkillRepository.findByUserIdInWithSkill(ids).stream()
                .collect(Collectors.groupingBy(us -> us.getUser().getId()));
        Map<Long, double[]> ratings = new HashMap<>();
        for (Object[] row : reviewRepository.ratingSummaries(ids)) {
            ratings.put((Long) row[0], new double[]{((Number) row[1]).doubleValue(), ((Number) row[2]).doubleValue()});
        }
        Map<Long, MatchRelation> relations = relations(meId);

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
            double[] rating = ratings.getOrDefault(candidate.getId(), new double[]{0, 0});

            result.add(new MatchResponse(
                    candidate.getId(), candidate.getName(), candidate.getCity(), candidate.getBio(),
                    score,
                    Math.round(rating[0] * 10) / 10.0,
                    (long) rating[1],
                    relations.getOrDefault(candidate.getId(), MatchRelation.NONE),
                    intersect(myWanted, theirOffered, theirSkillById, theirLevel),
                    intersect(theirWanted, myOffered, mySkillById, myLevel)));
        }

        result.sort(Comparator.comparingInt(MatchResponse::score).reversed()
                .thenComparing(Comparator.comparingDouble(MatchResponse::averageRating).reversed())
                .thenComparing(MatchResponse::name)
                .thenComparing(MatchResponse::userId));
        return result.size() > MAX_RESULTS ? result.subList(0, MAX_RESULTS) : result;
    }

    private Map<Long, MatchRelation> relations(Long meId) {
        Map<Long, MatchRelation> map = new HashMap<>();
        for (Object[] row : requestRepository.findPairsByStatusInvolving(RequestStatus.PENDING, meId)) {
            Long sender = (Long) row[0];
            Long receiver = (Long) row[1];
            if (sender.equals(meId)) map.put(receiver, MatchRelation.REQUEST_SENT);
            else map.putIfAbsent(sender, MatchRelation.REQUEST_RECEIVED);
        }
        return map;
    }

    private Set<Long> counterparts(List<Object[]> pairs, Long meId) {
        Set<Long> others = new HashSet<>();
        for (Object[] row : pairs) {
            Long sender = (Long) row[0];
            Long receiver = (Long) row[1];
            others.add(sender.equals(meId) ? receiver : sender);
        }
        return others;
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
