package com.matchme.dto;

// Whether a user is online right now. Used by GET /users/{id}/online and /user/queue/online.
public record OnlineResponse(Long id, boolean online) {
}