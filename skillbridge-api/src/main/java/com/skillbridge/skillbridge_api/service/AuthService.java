package com.skillbridge.skillbridge_api.service;

import com.skillbridge.skillbridge_api.dto.AuthResponse;
import com.skillbridge.skillbridge_api.dto.ForgotPasswordRequest;
import com.skillbridge.skillbridge_api.dto.MessageResponse;
import com.skillbridge.skillbridge_api.dto.ResetPasswordRequest;
import com.skillbridge.skillbridge_api.dto.LoginRequest;
import com.skillbridge.skillbridge_api.dto.RegisterRequest;
import com.skillbridge.skillbridge_api.dto.UserResponse;
import com.skillbridge.skillbridge_api.entity.PasswordResetToken;
import com.skillbridge.skillbridge_api.entity.User;
import com.skillbridge.skillbridge_api.exception.ApiException;
import com.skillbridge.skillbridge_api.repository.PasswordResetTokenRepository;
import com.skillbridge.skillbridge_api.repository.UserRepository;
import com.skillbridge.skillbridge_api.security.JwtService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final PasswordResetTokenRepository resetTokenRepository;
    private final boolean showResetLink;

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    private static final long RESET_MINUTES = 30;
    private static final SecureRandom RANDOM = new SecureRandom();
    static final String SAME_ANSWER = "If that email is registered, a reset link has been created.";

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService,
                       PasswordResetTokenRepository resetTokenRepository,
                       @Value("${app.show-reset-link:false}") boolean showResetLink) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.resetTokenRepository = resetTokenRepository;
        this.showResetLink = showResetLink;
    }

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        String email = req.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "Email is already registered");
        }
        User user = new User();
        user.setName(req.getName().trim());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(req.getPassword()));
        user = userRepository.save(user);
        return new AuthResponse(jwtService.generateToken(user.getId(), user.getEmail()), UserResponse.from(user));
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest req) {
        String email = req.getEmail().trim().toLowerCase();
        User user = userRepository.findByEmail(email)
                .filter(u -> passwordEncoder.matches(req.getPassword(), u.getPasswordHash()))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));
        return new AuthResponse(jwtService.generateToken(user.getId(), user.getEmail()), UserResponse.from(user));
    }

    @Transactional
    public MessageResponse forgotPassword(ForgotPasswordRequest req) {
        String email = req.getEmail().trim().toLowerCase();
        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null) return new MessageResponse(SAME_ANSWER);

        resetTokenRepository.deleteByUserId(user.getId());
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        PasswordResetToken saved = new PasswordResetToken();
        saved.setUser(user);
        saved.setTokenHash(hash(token));
        saved.setExpiresAt(LocalDateTime.now().plusMinutes(RESET_MINUTES));
        resetTokenRepository.save(saved);

        String path = "/reset-password?token=" + token;
        log.info("PASSWORD RESET for {}: open {} (valid {} minutes)", email, path, RESET_MINUTES);
        return new MessageResponse(SAME_ANSWER, showResetLink ? path : null);
    }

    @Transactional
    public MessageResponse resetPassword(ResetPasswordRequest req) {
        PasswordResetToken saved = resetTokenRepository.findByHashWithUser(hash(req.getToken().trim()))
                .filter(t -> t.getExpiresAt().isAfter(LocalDateTime.now()))
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "This reset link is invalid or has expired"));
        User user = saved.getUser();
        user.setPasswordHash(passwordEncoder.encode(req.getNewPassword()));
        resetTokenRepository.deleteByUserId(user.getId());
        return new MessageResponse("Password changed. You can log in now.");
    }

    private static String hash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
