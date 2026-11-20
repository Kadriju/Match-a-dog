package com.matchme.controller;

import com.matchme.dto.OnlineResponse;
import com.matchme.service.PresenceService;
import com.matchme.service.VisibilityService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PresenceController {

    private final PresenceService presence;
    private final VisibilityService visibilityService;

    public PresenceController(PresenceService presence, VisibilityService visibilityService) {
        this.presence = presence;
        this.visibilityService = visibilityService;
    }

    // Whether the user is online right now. 
    @GetMapping("/users/{id}/online")
    public OnlineResponse online(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        visibilityService.requireVisible(Long.valueOf(jwt.getSubject()), id);
        return new OnlineResponse(id, presence.isOnline(id));
    }
}