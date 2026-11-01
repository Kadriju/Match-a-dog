package com.matchme.dto;

import com.matchme.entity.ChatMessage;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

public record MessageResponse(Long id, Long senderId, String text, OffsetDateTime sentAt) {

    public static MessageResponse from(ChatMessage message) {
        return new MessageResponse(
                message.getId(), message.getSenderId(), message.getText(),
                // The API sends times in UTC (see docs/api.md).
                message.getSentAt().withOffsetSameInstant(ZoneOffset.UTC));
    }
}