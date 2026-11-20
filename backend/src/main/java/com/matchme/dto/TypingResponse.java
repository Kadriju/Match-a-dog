package com.matchme.dto;

// Sent to the other user: "this user is typing".
public record TypingResponse(Long userId) {}