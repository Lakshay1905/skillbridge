package com.skillbridge.skillbridge_api.service;

import com.skillbridge.skillbridge_api.dto.AnswerRequest;
import com.skillbridge.skillbridge_api.dto.AnswerResponse;
import com.skillbridge.skillbridge_api.entity.Answer;
import com.skillbridge.skillbridge_api.entity.AnswerVote;
import com.skillbridge.skillbridge_api.entity.Question;
import com.skillbridge.skillbridge_api.entity.User;
import com.skillbridge.skillbridge_api.exception.ApiException;
import com.skillbridge.skillbridge_api.repository.AnswerRepository;
import com.skillbridge.skillbridge_api.repository.AnswerVoteRepository;
import com.skillbridge.skillbridge_api.repository.QuestionRepository;
import com.skillbridge.skillbridge_api.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class AnswerService {

    private final AnswerRepository answerRepository;
    private final AnswerVoteRepository voteRepository;
    private final QuestionRepository questionRepository;
    private final UserRepository userRepository;

    public AnswerService(AnswerRepository answerRepository, AnswerVoteRepository voteRepository,
                         QuestionRepository questionRepository, UserRepository userRepository) {
        this.answerRepository = answerRepository;
        this.voteRepository = voteRepository;
        this.questionRepository = questionRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<AnswerResponse> answersOf(Long meId, Long questionId) {
        List<Answer> answers = answerRepository.findByQuestionIdWithAuthor(questionId);
        if (answers.isEmpty()) return List.of();
        List<Long> ids = answers.stream().map(Answer::getId).toList();
        Map<Long, Long> votes = new HashMap<>();
        for (Object[] row : voteRepository.countsByAnswer(ids)) {
            votes.put((Long) row[0], ((Number) row[1]).longValue());
        }
        Set<Long> mine = new HashSet<>(voteRepository.findVotedAnswerIds(meId, ids));
        return answers.stream()
                .map(a -> AnswerResponse.from(a, votes.getOrDefault(a.getId(), 0L), mine.contains(a.getId())))
                .sorted(Comparator.comparing(AnswerResponse::accepted).reversed()
                        .thenComparing(Comparator.comparingLong(AnswerResponse::votes).reversed()))
                .toList();
    }

    @Transactional
    public AnswerResponse create(Long meId, Long questionId, AnswerRequest req) {
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Question not found"));
        if (answerRepository.existsByQuestionIdAndAuthorId(questionId, meId)) {
            throw new ApiException(HttpStatus.CONFLICT, "You have already answered this question. Edit your answer instead.");
        }
        User me = userRepository.findById(meId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
        Answer answer = new Answer();
        answer.setQuestion(question);
        answer.setAuthor(me);
        answer.setBody(req.getBody().trim());
        return AnswerResponse.from(answerRepository.save(answer), 0, false);
    }

    @Transactional
    public AnswerResponse update(Long meId, Long answerId, AnswerRequest req) {
        Answer answer = load(answerId);
        requireAuthor(meId, answer);
        answer.setBody(req.getBody().trim());
        return respond(meId, answer);
    }

    @Transactional
    public void delete(Long meId, Long answerId) {
        Answer answer = load(answerId);
        requireAuthor(meId, answer);
        voteRepository.deleteByAnswerIds(List.of(answerId));
        answerRepository.delete(answer);
    }

    @Transactional
    public AnswerResponse vote(Long meId, Long answerId) {
        Answer answer = load(answerId);
        if (answer.getAuthor().getId().equals(meId)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "You cannot vote for your own answer");
        }
        if (voteRepository.existsByAnswerIdAndUserId(answerId, meId)) {
            throw new ApiException(HttpStatus.CONFLICT, "You have already voted for this answer");
        }
        AnswerVote vote = new AnswerVote();
        vote.setAnswer(answer);
        vote.setUser(userRepository.findById(meId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found")));
        voteRepository.save(vote);
        return respond(meId, answer);
    }

    @Transactional
    public AnswerResponse unvote(Long meId, Long answerId) {
        Answer answer = load(answerId);
        voteRepository.findByAnswerIdAndUserId(answerId, meId).ifPresent(voteRepository::delete);
        return respond(meId, answer);
    }

    @Transactional
    public AnswerResponse accept(Long meId, Long answerId) {
        Answer answer = load(answerId);
        requireAsker(meId, answer);
        if (answer.getAuthor().getId().equals(meId)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "You cannot accept your own answer");
        }
        for (Answer other : answerRepository.findAcceptedOfQuestion(answer.getQuestion().getId())) {
            other.setAccepted(false);
        }
        answer.setAccepted(true);
        return respond(meId, answer);
    }

    @Transactional
    public AnswerResponse unaccept(Long meId, Long answerId) {
        Answer answer = load(answerId);
        requireAsker(meId, answer);
        answer.setAccepted(false);
        return respond(meId, answer);
    }

    private Answer load(Long answerId) {
        return answerRepository.findById(answerId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Answer not found"));
    }

    private void requireAuthor(Long meId, Answer answer) {
        if (!answer.getAuthor().getId().equals(meId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You can only change your own answer");
        }
    }

    private void requireAsker(Long meId, Answer answer) {
        if (!answer.getQuestion().getAuthor().getId().equals(meId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Only the person who asked the question can accept an answer");
        }
    }

    private AnswerResponse respond(Long meId, Answer answer) {
        return AnswerResponse.from(answer, voteRepository.countByAnswerId(answer.getId()),
                voteRepository.existsByAnswerIdAndUserId(answer.getId(), meId));
    }
}
