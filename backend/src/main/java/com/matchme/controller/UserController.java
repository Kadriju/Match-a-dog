package com.matchme.controller;

import com.matchme.dto.MeResponse;
import com.matchme.dto.ProfileResponse;
import com.matchme.dto.UpdateMeRequest;
import com.matchme.dto.UpdateProfileRequest;
import com.matchme.dto.UserResponse;
import com.matchme.service.ProfileService;
import com.matchme.service.UserService;
import com.matchme.service.VisibilityService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UserController {

    private final UserService userService;
    private final ProfileService profileService;
    private final VisibilityService visibilityService;

    public UserController(UserService userService, ProfileService profileService,
                          VisibilityService visibilityService) {
        this.userService = userService;
        this.profileService = profileService;
        this.visibilityService = visibilityService;
    }

    @GetMapping("/me")
    public MeResponse getMe(@AuthenticationPrincipal Jwt jwt) {
        return userService.getMe(Long.valueOf(jwt.getSubject()));
    }

    @PutMapping("/me")
    public MeResponse updateMe(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody UpdateMeRequest request) {
        return userService.updateMe(Long.valueOf(jwt.getSubject()), request);
    }

    @GetMapping("/me/profile")
    public ProfileResponse getMyProfile(@AuthenticationPrincipal Jwt jwt) {
        return profileService.getProfile(Long.valueOf(jwt.getSubject()));
    }

    @PutMapping("/me/profile")
    public ProfileResponse updateMyProfile(@AuthenticationPrincipal Jwt jwt,
                                           @Valid @RequestBody UpdateProfileRequest request) {
        return profileService.updateProfile(Long.valueOf(jwt.getSubject()), request);
    }

    @GetMapping("/users/{id}")
    public UserResponse getUser(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        visibilityService.requireVisible(Long.valueOf(jwt.getSubject()), id);
        return userService.getUser(id);
    }

    @GetMapping("/users/{id}/profile")
    public ProfileResponse getUserProfile(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        visibilityService.requireVisible(Long.valueOf(jwt.getSubject()), id);
        return profileService.getProfile(id);
    }
}