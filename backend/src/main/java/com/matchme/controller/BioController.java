package com.matchme.controller;

import com.matchme.dto.BioRequest;
import com.matchme.dto.BioResponse;
import com.matchme.service.BioService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class BioController {

    private final BioService bioService;

    public BioController(BioService bioService) {
        this.bioService = bioService;
    }

    @GetMapping("/me/bio")
    public BioResponse getMyBio(@AuthenticationPrincipal Jwt jwt) {
        return bioService.getBio(Long.valueOf(jwt.getSubject()));
    }

    @PutMapping("/me/bio")
    public BioResponse updateMyBio(@AuthenticationPrincipal Jwt jwt, @RequestBody BioRequest request) {
        return bioService.updateBio(Long.valueOf(jwt.getSubject()), request);
    }

    @GetMapping("/users/{id}/bio")
    public BioResponse getUserBio(@PathVariable Long id) {
        return bioService.getBio(id);
    }
}
