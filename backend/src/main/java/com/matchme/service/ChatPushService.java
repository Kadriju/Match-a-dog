package com.matchme.service;

import com.matchme.dto.MessageResponse;
import com.matchme.dto.UnreadChangeResponse;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import com.matchme.dto.TypingResponse;

@Service
public class ChatPushService {

    private final SimpMessagingTemplate messagingTemplate;

    public ChatPushService(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    // A new message for the receiver, on /user/queue/messages.
    public void pushMessage(Long receiverId, MessageResponse message) {
        messagingTemplate.convertAndSendToUser(String.valueOf(receiverId), "/queue/messages", message);
    }

    // The number of unread messages from `fromUserId` changed, on /user/queue/unread.
    public void pushUnread(Long receiverId, Long fromUserId, int unreadCount) {
        messagingTemplate.convertAndSendToUser(String.valueOf(receiverId), "/queue/unread",
                new UnreadChangeResponse(fromUserId, unreadCount));
    }

    // The other user is typing, on /user/queue/typing.
    public void pushTyping(Long receiverId, Long fromUserId) {
        messagingTemplate.convertAndSendToUser(String.valueOf(receiverId), "/queue/typing",
                new TypingResponse(fromUserId));
    }
}