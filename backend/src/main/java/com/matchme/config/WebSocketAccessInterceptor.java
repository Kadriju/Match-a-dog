package com.matchme.config;

import java.util.Set;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessagingException;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;

public class WebSocketAccessInterceptor implements ChannelInterceptor {

    private static final Set<String> SUBSCRIBE_ALLOWED = Set.of(
            "/user/queue/messages",
            "/user/queue/unread",
            "/user/queue/typing",
            "/user/queue/online");

    private static final Set<String> SEND_ALLOWED = Set.of("/app/typing");

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor =
                MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (accessor == null || accessor.getCommand() == null) {
            return message;
        }
        StompCommand command = accessor.getCommand();
        String destination = accessor.getDestination();

        if (command == StompCommand.SUBSCRIBE) {
            if (accessor.getUser() == null || !SUBSCRIBE_ALLOWED.contains(destination)) {
                throw new MessagingException("Subscription not allowed");
            }
        } else if (command == StompCommand.SEND) {
            if (accessor.getUser() == null || !SEND_ALLOWED.contains(destination)) {
                throw new MessagingException("Sending not allowed");
            }
        }
        return message;
    }
}