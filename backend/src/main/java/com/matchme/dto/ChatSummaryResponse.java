package com.matchme.dto;

import java.time.OffsetDateTime;

public record ChatSummaryResponse(
        Long userId, String lastMessage, OffsetDateTime lastMessageAt, int unreadCount) {
}
