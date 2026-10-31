package com.matchme.controller;

import com.matchme.dto.DismissRequest;
import com.matchme.service.DismissalService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DismissalController {

    private final DismissalService dismissalService;

    public DismissalController(DismissalService dismissalService) {
        this.dismissalService = dismissalService;
    }

    @PostMapping("/dismissals")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void dismiss(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody DismissRequest request) {
        dismissalService.dismiss(Long.valueOf(jwt.getSubject()), request.userId());
    }
}