package com.skillbridge.skillbridge_api.service;

import com.skillbridge.skillbridge_api.dto.QuestionDetailResponse;
import com.skillbridge.skillbridge_api.dto.QuestionRequest;
import com.skillbridge.skillbridge_api.dto.QuestionSummaryResponse;
import com.skillbridge.skillbridge_api.entity.Question;
import com.skillbridge.skillbridge_api.entity.Skill;
import com.skillbridge.skillbridge_api.exception.ApiException;
import com.skillbridge.skillbridge_api.repository.AnswerRepository;
import com.skillbridge.skillbridge_api.repository.AnswerVoteRepository;
import com.skillbridge.skillbridge_api.repository.QuestionRepository;
import com.skillbridge.skillbridge_api.repository.SkillRepository;
import com.skillbridge.skillbridge_api.repository.UserRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class QuestionService {

    private static final int MAX_LIST = 100;

    private final QuestionRepository questionRepository;
    private final AnswerRepository answerRepository;
    private final AnswerVoteRepository voteRepository;
    private final SkillRepository skillRepository;
    private final UserRepository userRepository;
    private final AnswerService answerService;

    public QuestionService(QuestionRepository questionRepository, AnswerRepository answerRepository,
                           AnswerVoteRepository voteRepository, SkillRepository skillRepository,
                           UserRepository userRepository, AnswerService answerService) {
        this.questionRepository = questionRepository;
        this.answerRepository = answerRepository;
        this.voteRepository = voteRepository;
        this.skillRepository = skillRepository;
        this.userRepository = userRepository;
        this.answerService = answerService;
    }

    @Transactional(readOnly = true)
    public List<QuestionSummaryResponse> list(Long skillId) {
        PageRequest page = PageRequest.of(0, MAX_LIST);
        List<Question> questions = skillId == null
                ? questionRepository.findLatest(page)
                : questionRepository.findLatestBySkill(skillId, page);
        if (questions.isEmpty()) return List.of();
        Map<Long, long[]> counts = new HashMap<>();
        for (Object[] row : answerRepository.countsByQuestion(questions.stream().map(Question::getId).toList())) {
            counts.put((Long) row[0], new long[]{((Number) row[1]).longValue(), ((Number) row[2]).longValue()});
        }
        return questions.stream().map(q -> {
            long[] c = counts.getOrDefault(q.getId(), new long[]{0, 0});
            return QuestionSummaryResponse.from(q, (int) c[0], c[1] > 0);
        }).toList();
    }

    @Transactional(readOnly = true)
    public QuestionDetailResponse get(Long meId, Long id) {
        Question question = load(id);
        return QuestionDetailResponse.from(question, answerService.answersOf(meId, id));
    }

    @Transactional
    public QuestionDetailResponse create(Long meId, QuestionRequest req) {
        Question question = new Question();
        question.setAuthor(userRepository.findById(meId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found")));
        apply(question, req);
        question = questionRepository.save(question);
        return QuestionDetailResponse.from(question, List.of());
    }

    @Transactional
    public QuestionDetailResponse update(Long meId, Long id, QuestionRequest req) {
        Question question = load(id);
        requireAuthor(meId, question);
        apply(question, req);
        return QuestionDetailResponse.from(question, answerService.answersOf(meId, id));
    }

    @Transactional
    public void delete(Long meId, Long id) {
        Question question = load(id);
        requireAuthor(meId, question);
        List<Long> answerIds = answerRepository.findIdsByQuestionId(id);
        if (!answerIds.isEmpty()) voteRepository.deleteByAnswerIds(answerIds);
        answerRepository.deleteByQuestionId(id);
        questionRepository.delete(question);
    }

    private Question load(Long id) {
        return questionRepository.findDetailById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Question not found"));
    }

    private void requireAuthor(Long meId, Question question) {
        if (!question.getAuthor().getId().equals(meId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You can only change your own question");
        }
    }

    private void apply(Question question, QuestionRequest req) {
        Skill skill = skillRepository.findById(req.getSkillId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Skill not found"));
        question.setSkill(skill);
        question.setTitle(req.getTitle().trim());
        question.setBody(req.getBody().trim());
    }
}
