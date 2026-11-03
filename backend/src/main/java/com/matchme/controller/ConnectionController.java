package com.matchme.controller;

import com.matchme.dto.DismissRequest;
import com.matchme.service.ConnectionService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ConnectionController {

    private final ConnectionService connectionService;

    public ConnectionController(ConnectionService connectionService) {
        this.connectionService = connectionService;
    }

    @GetMapping("/connections")
    public List<Long> connections(@AuthenticationPrincipal Jwt jwt) {
        return connectionService.connectedIds(userId(jwt));
    }

    @PostMapping("/connections/requests")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void sendRequest(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody DismissRequest request) {
        connectionService.sendRequest(userId(jwt), request.userId());
    }

    @GetMapping("/connections/requests")
    public List<Long> incomingRequests(@AuthenticationPrincipal Jwt jwt) {
        return connectionService.incomingRequestIds(userId(jwt));
    }

    @PostMapping("/connections/requests/{userId}/accept")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void accept(@AuthenticationPrincipal Jwt jwt, @PathVariable Long userId) {
        connectionService.accept(userId(jwt), userId);
    }

    @PostMapping("/connections/requests/{userId}/reject")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reject(@AuthenticationPrincipal Jwt jwt, @PathVariable Long userId) {
        connectionService.reject(userId(jwt), userId);
    }

    @DeleteMapping("/connections/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void disconnect(@AuthenticationPrincipal Jwt jwt, @PathVariable Long userId) {
        connectionService.disconnect(userId(jwt), userId);
    }

    private static Long userId(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }
}
