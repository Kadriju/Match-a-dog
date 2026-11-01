package com.matchme.dto;

import com.matchme.entity.ChatMessage;
import java.time.OffsetDateTime;

public record MessageResponse(Long id, Long senderId, String text, OffsetDateTime sentAt) {

    public static MessageResponse from(ChatMessage message) {
        return new MessageResponse(
                message.getId(), message.getSenderId(), message.getText(), message.getSentAt());
    }
}