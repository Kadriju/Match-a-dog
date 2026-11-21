package com.matchme.config;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.security.Principal;
import org.junit.jupiter.api.Test;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessagingException;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.MessageBuilder;

class WebSocketAccessInterceptorTest {

    private final WebSocketAccessInterceptor interceptor = new WebSocketAccessInterceptor();

    private Message<byte[]> message(StompCommand command, String destination, boolean loggedIn) {
        StompHeaderAccessor accessor = StompHeaderAccessor.create(command);
        accessor.setDestination(destination);
        if (loggedIn) {
            Principal user = () -> "5";
            accessor.setUser(user);
        }
        accessor.setLeaveMutable(true);
        return MessageBuilder.createMessage(new byte[0], accessor.getMessageHeaders());
    }

    @Test
    void aUserMaySubscribeToTheirOwnQueues() {
        for (String queue : new String[] {"messages", "unread", "typing", "online"}) {
            assertDoesNotThrow(() -> interceptor.preSend(
                    message(StompCommand.SUBSCRIBE, "/user/queue/" + queue, true), null));
        }
    }

    @Test
    void aUserMaySendTyping() {
        assertDoesNotThrow(() -> interceptor.preSend(
                message(StompCommand.SEND, "/app/typing", true), null));
    }

    @Test
    void subscribingToAnythingElseIsRefused() {
        for (String destination : new String[] {"/queue/messages", "/topic/x", "/user/queue/other"}) {
            assertThrows(MessagingException.class, () -> interceptor.preSend(
                    message(StompCommand.SUBSCRIBE, destination, true), null));
        }
    }

    @Test
    void sendingStraightIntoAQueueIsRefused() {
        for (String destination : new String[] {"/queue/messages", "/user/queue/messages", "/user/5/queue/messages"}) {
            assertThrows(MessagingException.class, () -> interceptor.preSend(
                    message(StompCommand.SEND, destination, true), null));
        }
    }

    @Test
    void aConnectionWithoutAUserIsRefused() {
        assertThrows(MessagingException.class, () -> interceptor.preSend(
                message(StompCommand.SUBSCRIBE, "/user/queue/messages", false), null));
        assertThrows(MessagingException.class, () -> interceptor.preSend(
                message(StompCommand.SEND, "/app/typing", false), null));
    }
}