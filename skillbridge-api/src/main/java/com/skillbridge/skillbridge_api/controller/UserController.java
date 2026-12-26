package com.skillbridge.skillbridge_api.controller;

import com.skillbridge.skillbridge_api.dto.ChangePasswordRequest;
import com.skillbridge.skillbridge_api.dto.MessageResponse;
import com.skillbridge.skillbridge_api.dto.PublicProfileResponse;
import com.skillbridge.skillbridge_api.dto.UpdateProfileRequest;
import com.skillbridge.skillbridge_api.dto.ReviewResponse;
import com.skillbridge.skillbridge_api.dto.UserResponse;
import com.skillbridge.skillbridge_api.service.ReviewService;
import com.skillbridge.skillbridge_api.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final ReviewService reviewService;

    public UserController(UserService userService, ReviewService reviewService) {
        this.userService = userService;
        this.reviewService = reviewService;
    }

    @GetMapping("/me")
    public UserResponse me(@AuthenticationPrincipal Long userId) {
        return userService.getById(userId);
    }

    @PutMapping("/me")
    public UserResponse updateMe(@AuthenticationPrincipal Long userId, @Valid @RequestBody UpdateProfileRequest req) {
        return userService.updateMe(userId, req);
    }

    @PutMapping("/me/password")
    public MessageResponse changePassword(@AuthenticationPrincipal Long userId, @Valid @RequestBody ChangePasswordRequest req) {
        userService.changePassword(userId, req);
        return new MessageResponse("Password changed");
    }

    @GetMapping("/{id}")
    public PublicProfileResponse publicProfile(@PathVariable Long id) {
        return userService.getPublicProfile(id);
    }

    @GetMapping("/{id}/reviews")
    public List<ReviewResponse> reviews(@PathVariable Long id) {
        return reviewService.listForUser(id);
    }
}
