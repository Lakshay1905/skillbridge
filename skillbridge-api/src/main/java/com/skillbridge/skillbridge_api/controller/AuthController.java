package com.skillbridge.skillbridge_api.controller;

import com.skillbridge.skillbridge_api.dto.AuthResponse;
import com.skillbridge.skillbridge_api.dto.ForgotPasswordRequest;
import com.skillbridge.skillbridge_api.dto.MessageResponse;
import com.skillbridge.skillbridge_api.dto.ResetPasswordRequest;
import com.skillbridge.skillbridge_api.dto.LoginRequest;
import com.skillbridge.skillbridge_api.dto.RegisterRequest;
import com.skillbridge.skillbridge_api.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody RegisterRequest req) {
        return authService.register(req);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest req) {
        return authService.login(req);
    }

    @PostMapping("/forgot-password")
    public MessageResponse forgotPassword(@Valid @RequestBody ForgotPasswordRequest req) {
        return authService.forgotPassword(req);
    }

    @PostMapping("/reset-password")
    public MessageResponse resetPassword(@Valid @RequestBody ResetPasswordRequest req) {
        return authService.resetPassword(req);
    }
}
