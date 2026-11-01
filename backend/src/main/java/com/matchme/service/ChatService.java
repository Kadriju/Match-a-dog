package com.matchme.service;

import com.matchme.dto.MessageResponse;
import com.matchme.entity.ChatMessage;
import com.matchme.exception.NotFoundException;
import com.matchme.exception.ValidationException;
import com.matchme.repository.ChatMessageRepository;
import com.matchme.repository.ConnectionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ChatService {

    private static final int MAX_LENGTH = 1000;

    private final ConnectionRepository connections;
    private final ChatMessageRepository messages;

    public ChatService(ConnectionRepository connections, ChatMessageRepository messages) {
        this.connections = connections;
        this.messages = messages;
    }

    // Saves a message from the sender to a connected user and returns it.
    @Transactional
    public MessageResponse sendMessage(Long senderId, Long receiverId, String text) {
        String trimmed = text == null ? "" : text.trim();
        if (trimmed.isEmpty() || trimmed.length() > MAX_LENGTH) {
            throw new ValidationException("text", "Text must be 1-" + MAX_LENGTH + " characters");
        }
        if (senderId.equals(receiverId) || !connections.areConnected(senderId, receiverId)) {
            throw new NotFoundException();
        }
        ChatMessage message = new ChatMessage();
        message.setSenderId(senderId);
        message.setReceiverId(receiverId);
        message.setText(trimmed);
        return MessageResponse.from(messages.saveAndFlush(message));
    }
}