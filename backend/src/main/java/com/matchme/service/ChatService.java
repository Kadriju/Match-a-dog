package com.matchme.service;

import com.matchme.dto.MessageResponse;
import com.matchme.dto.MessagePageResponse;
import com.matchme.dto.ChatSummaryResponse;
import com.matchme.entity.ChatMessage;
import com.matchme.exception.NotFoundException;
import com.matchme.exception.ValidationException;
import com.matchme.repository.ChatMessageRepository;
import com.matchme.repository.ConnectionRepository;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;


@Service
public class ChatService {

    private static final int MAX_LENGTH = 1000;
    private static final int DEFAULT_PAGE_SIZE = 20;
    private static final int MAX_PAGE_SIZE = 50;

    private final ConnectionRepository connections;
    private final ChatMessageRepository messages;
    private final ChatPushService pushService;

    public ChatService(ConnectionRepository connections, ChatMessageRepository messages,
                       ChatPushService pushService) {
        this.connections = connections;
        this.messages = messages;
        this.pushService = pushService;
        }

    // Saves a message from the sender to a connected user and returns it.
    @Transactional
    public MessageResponse sendMessage(Long senderId, Long receiverId, String text) {
        String trimmed = text == null ? "" : text.trim();
        if (trimmed.isEmpty() || trimmed.length() > MAX_LENGTH) {
            throw new ValidationException("text", "Text must be 1-" + MAX_LENGTH + " characters");
        }
      requireConnected(senderId, receiverId);
        ChatMessage message = new ChatMessage();
        message.setSenderId(senderId);
        message.setReceiverId(receiverId);
        message.setText(trimmed);
        MessageResponse saved = MessageResponse.from(messages.saveAndFlush(message));
        // Push only after the message is committed, so the receiver never gets a message
        // that is not in the database yet.
        afterCommit(() -> {
            pushService.pushMessage(receiverId, saved);
            pushService.pushUnread(receiverId, senderId, (int) messages.countUnread(senderId, receiverId));
        });
        return saved;
    }

    // Runs the action after the current transaction has committed.
    private static void afterCommit(Runnable action) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    action.run();
                }
            });
        } else {
            action.run();
        }
    }

   // One page of the shared history, oldest first. `before` is a message id:
    // only older messages are returned, so a new message never shifts the pages.
    @Transactional(readOnly = true)
    public MessagePageResponse getHistory(Long userId, Long otherId, Long before, Integer size) {
        int pageSize = size == null ? DEFAULT_PAGE_SIZE : size;
        if (pageSize < 1 || pageSize > MAX_PAGE_SIZE) {
            throw new ValidationException("size", "Must be between 1 and " + MAX_PAGE_SIZE);
        }
        if (before != null && before < 1) {
            throw new ValidationException("before", "Must be a positive number");
        }
        requireConnected(userId, otherId);

        // One extra row tells us whether older messages exist.
        PageRequest limit = PageRequest.of(0, pageSize + 1);
        List<ChatMessage> rows = before == null
                ? messages.findNewestBetween(userId, otherId, limit)
                : messages.findOlderBetween(userId, otherId, before, limit);
        boolean hasMore = rows.size() > pageSize;
        List<ChatMessage> page = new ArrayList<>(hasMore ? rows.subList(0, pageSize) : rows);
        Collections.reverse(page); // newest first from the database, oldest first for the client
        return new MessagePageResponse(page.stream().map(MessageResponse::from).toList(), hasMore);
    }

    // The chat list: connected users the caller has messages with, most recent first.
    @Transactional(readOnly = true)
    public List<ChatSummaryResponse> listChats(Long userId) {
        Set<Long> connected = new HashSet<>(connections.findConnectedUserIds(userId));
        List<ChatSummaryResponse> result = new ArrayList<>();
        for (ChatMessage last : messages.findLastMessagePerChat(userId)) {
            Long partnerId = last.getSenderId().equals(userId) ? last.getReceiverId() : last.getSenderId();
            if (connected.contains(partnerId)) {
                // unreadCount: messages from the partner to the caller that are not read yet
                int unread = (int) messages.countUnread(partnerId, userId);
                result.add(new ChatSummaryResponse(partnerId, last.getText(),
                        last.getSentAt().withOffsetSameInstant(ZoneOffset.UTC), unread));
            }
        }
        return result;
    }

    // Marks every message from `otherId` to the user as read. Also fine when there was nothing.
    @Transactional
    public void markRead(Long userId, Long otherId) {
        requireConnected(userId, otherId);
        int marked = messages.markRead(otherId, userId, OffsetDateTime.now(ZoneOffset.UTC));
        if (marked > 0) {
            // the unread count from `otherId` is 0 now: tell the user (e.g. their other window)
            afterCommit(() -> pushService.pushUnread(userId, otherId, 0));
        }
    }


    // Tells a connected user that the sender is typing. Nothing is saved.
    // Not connected, or an unknown user: nothing happens (a typing event has no HTTP answer).
    public void typing(Long senderId, Long receiverId) {
        if (receiverId == null || senderId.equals(receiverId)
                || !connections.areConnected(senderId, receiverId)) {
            return;
        }
        pushService.pushTyping(receiverId, senderId);
    }

    // How many messages from `otherId` the user has not read yet.
    @Transactional(readOnly = true)
    public int unreadFrom(Long userId, Long otherId) {
        return (int) messages.countUnread(otherId, userId);
    }

    // Unknown users and users that are not connected both give 404.
    private void requireConnected(Long userId, Long otherId) {
        if (userId.equals(otherId) || !connections.areConnected(userId, otherId)) {
            throw new NotFoundException();
        }
    }
}