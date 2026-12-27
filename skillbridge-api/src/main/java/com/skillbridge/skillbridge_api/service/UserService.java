package com.skillbridge.skillbridge_api.service;

import com.skillbridge.skillbridge_api.dto.ChangePasswordRequest;
import com.skillbridge.skillbridge_api.dto.PublicProfileResponse;
import com.skillbridge.skillbridge_api.dto.UpdateProfileRequest;
import com.skillbridge.skillbridge_api.dto.UserResponse;
import com.skillbridge.skillbridge_api.dto.UserSkillResponse;
import com.skillbridge.skillbridge_api.entity.User;
import com.skillbridge.skillbridge_api.enums.SkillType;
import com.skillbridge.skillbridge_api.exception.ApiException;
import com.skillbridge.skillbridge_api.repository.AnswerRepository;
import com.skillbridge.skillbridge_api.repository.ReviewRepository;
import com.skillbridge.skillbridge_api.repository.UserRepository;
import com.skillbridge.skillbridge_api.repository.UserSkillRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final UserSkillRepository userSkillRepository;
    private final ReviewRepository reviewRepository;
    private final AnswerRepository answerRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, UserSkillRepository userSkillRepository,
                       ReviewRepository reviewRepository, AnswerRepository answerRepository,
                       PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
        this.userSkillRepository = userSkillRepository;
        this.reviewRepository = reviewRepository;
        this.answerRepository = answerRepository;
    }

    @Transactional
    public void changePassword(Long userId, ChangePasswordRequest req) {
        User user = findUser(userId);
        if (!passwordEncoder.matches(req.getCurrentPassword(), user.getPasswordHash())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Current password is not correct");
        }
        if (req.getCurrentPassword().equals(req.getNewPassword())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "New password must be different from the current one");
        }
        user.setPasswordHash(passwordEncoder.encode(req.getNewPassword()));
    }

    @Transactional(readOnly = true)
    public UserResponse getById(Long id) {
        return UserResponse.from(findUser(id));
    }

    @Transactional
    public UserResponse updateMe(Long id, UpdateProfileRequest req) {
        User user = findUser(id);
        user.setName(req.getName().trim());
        user.setBio(blankToNull(req.getBio()));
        user.setCity(blankToNull(req.getCity()));
        return UserResponse.from(user);
    }

    @Transactional(readOnly = true)
    public PublicProfileResponse getPublicProfile(Long id) {
        User user = findUser(id);
        List<UserSkillResponse> skills = userSkillRepository.findByUserIdWithSkill(id).stream()
                .map(UserSkillResponse::from).toList();
        List<UserSkillResponse> offered = skills.stream().filter(s -> s.type() == SkillType.OFFERED).toList();
        List<UserSkillResponse> wanted = skills.stream().filter(s -> s.type() == SkillType.WANTED).toList();

        Double avg = reviewRepository.averageRatingForUser(id);
        double rounded = avg == null ? 0 : Math.round(avg * 10) / 10.0;
        return new PublicProfileResponse(user.getId(), user.getName(), user.getCity(), user.getBio(),
                offered, wanted, rounded, reviewRepository.countByRevieweeId(id),
                answerRepository.countByAuthorId(id), answerRepository.countByAuthorIdAndAcceptedTrue(id));
    }

    private User findUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
