package com.matchme.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.matchme.dto.MessageResponse;
import com.matchme.dto.RegisterRequest;
import com.matchme.entity.Connection;
import com.matchme.exception.NotFoundException;
import com.matchme.exception.ValidationException;
import com.matchme.repository.ChatMessageRepository;
import com.matchme.repository.ConnectionRepository;
import java.time.ZoneOffset;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class ChatServiceTest {

    @Autowired
    private AuthService authService;
    @Autowired
    private ConnectionRepository connections;
    @Autowired
    private ChatMessageRepository messages;
    @Autowired
    private ChatService chatService;

    private Long register(String role) {
        String email = role + "-" + UUID.randomUUID() + "@test.example";
        return authService.register(new RegisterRequest(email, "secret123", "Test " + role, role));
    }

    private void connect(Long requesterId, Long receiverId, String status) {
        Connection connection = new Connection();
        connection.setRequesterId(requesterId);
        connection.setReceiverId(receiverId);
        connection.setStatus(status);
        connections.saveAndFlush(connection);
    }

    @Test
    void connectedUsersCanSendAMessageAndItIsSaved() {
        Long adopterId = register("adopter");
        Long dogId = register("dog");
        connect(adopterId, dogId, Connection.ACCEPTED);

        MessageResponse response = chatService.sendMessage(adopterId, dogId, "  Hi!  ");

        assertEquals("Hi!", response.text());
        assertEquals(adopterId, response.senderId());
        assertNotNull(response.id());
        assertNotNull(response.sentAt());
        assertEquals(ZoneOffset.UTC, response.sentAt().getOffset());
        assertTrue(messages.findById(response.id()).isPresent());
    }

    @Test
    void theOtherUserCanSendToo() {
        Long adopterId = register("adopter");
        Long dogId = register("dog");
        connect(adopterId, dogId, Connection.ACCEPTED);

        MessageResponse response = chatService.sendMessage(dogId, adopterId, "Woof");

        assertEquals(dogId, response.senderId());
    }

    @Test
    void notConnectedUsersGetNotFound() {
        Long adopterId = register("adopter");
        Long dogId = register("dog");

        assertThrows(NotFoundException.class,
                () -> chatService.sendMessage(adopterId, dogId, "Hello"));
    }

    @Test
    void aPendingRequestIsNotEnough() {
        Long adopterId = register("adopter");
        Long dogId = register("dog");
        connect(adopterId, dogId, Connection.PENDING);

        assertThrows(NotFoundException.class,
                () -> chatService.sendMessage(adopterId, dogId, "Hello"));
    }

    @Test
    void emptyOrTooLongTextIsRejected() {
        Long adopterId = register("adopter");
        Long dogId = register("dog");
        connect(adopterId, dogId, Connection.ACCEPTED);

        assertThrows(ValidationException.class,
                () -> chatService.sendMessage(adopterId, dogId, "   "));
        assertThrows(ValidationException.class,
                () -> chatService.sendMessage(adopterId, dogId, "a".repeat(1001)));
    }
}
