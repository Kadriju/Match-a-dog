package com.matchme.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.matchme.dto.ChatSummaryResponse;
import com.matchme.dto.MessagePageResponse;
import com.matchme.dto.MessageResponse;
import com.matchme.dto.RegisterRequest;
import com.matchme.entity.Connection;
import com.matchme.exception.NotFoundException;
import com.matchme.exception.ValidationException;
import com.matchme.repository.ConnectionRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class ChatHistoryTest {

    @Autowired
    private AuthService authService;
    @Autowired
    private ConnectionRepository connections;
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

    private List<Long> ids(MessagePageResponse page) {
        return page.messages().stream().map(MessageResponse::id).toList();
    }

    @Test
    void pagingNeverSkipsOrRepeatsAMessage() {
        Long adopterId = register("adopter");
        Long dogId = register("dog");
        connect(adopterId, dogId, Connection.ACCEPTED);
        List<Long> sent = new ArrayList<>();
        for (int i = 0; i < 45; i++) {
            boolean adopterSends = i % 2 == 0;
            Long sender = adopterSends ? adopterId : dogId;
            Long receiver = adopterSends ? dogId : adopterId;
            sent.add(chatService.sendMessage(sender, receiver, "Message " + i).id());
        }

        MessagePageResponse page1 = chatService.getHistory(adopterId, dogId, null, 20);
        assertEquals(20, page1.messages().size());
        assertTrue(page1.hasMore());

        // A new message arrives while the user reads: older pages must not shift.
        chatService.sendMessage(adopterId, dogId, "A late message");

        MessagePageResponse page2 = chatService.getHistory(adopterId, dogId, page1.messages().get(0).id(), 20);
        assertEquals(20, page2.messages().size());
        assertTrue(page2.hasMore());
        MessagePageResponse page3 = chatService.getHistory(adopterId, dogId, page2.messages().get(0).id(), 20);
        assertEquals(5, page3.messages().size());
        assertFalse(page3.hasMore());

        List<Long> loaded = new ArrayList<>();
        loaded.addAll(ids(page3));
        loaded.addAll(ids(page2));
        loaded.addAll(ids(page1));
        assertEquals(sent, loaded);
    }

    @Test
    void bothUsersSeeTheSameHistory() {
        Long adopterId = register("adopter");
        Long dogId = register("dog");
        connect(adopterId, dogId, Connection.ACCEPTED);
        chatService.sendMessage(adopterId, dogId, "Hi");
        chatService.sendMessage(dogId, adopterId, "Hello");

        assertEquals(
                chatService.getHistory(adopterId, dogId, null, 20),
                chatService.getHistory(dogId, adopterId, null, 20));
    }

    @Test
    void notConnectedUsersCannotReadAHistory() {
        Long adopterId = register("adopter");
        Long dogId = register("dog");

        assertThrows(NotFoundException.class, () -> chatService.getHistory(adopterId, dogId, null, 20));
    }

    @Test
    void invalidPagingValuesAreRejected() {
        Long adopterId = register("adopter");
        Long dogId = register("dog");
        connect(adopterId, dogId, Connection.ACCEPTED);

        assertThrows(ValidationException.class, () -> chatService.getHistory(adopterId, dogId, null, 0));
        assertThrows(ValidationException.class, () -> chatService.getHistory(adopterId, dogId, null, 51));
        assertThrows(ValidationException.class, () -> chatService.getHistory(adopterId, dogId, 0L, 20));
    }

    @Test
    void chatListHasTheMostRecentlyActiveFirst() {
        Long adopterId = register("adopter");
        Long dogOne = register("dog");
        Long dogTwo = register("dog");
        Long dogWithoutMessages = register("dog");
        connect(adopterId, dogOne, Connection.ACCEPTED);
        connect(adopterId, dogTwo, Connection.ACCEPTED);
        connect(adopterId, dogWithoutMessages, Connection.ACCEPTED);

        chatService.sendMessage(adopterId, dogOne, "First to dog one");
        chatService.sendMessage(adopterId, dogTwo, "To dog two");
        chatService.sendMessage(dogOne, adopterId, "Latest from dog one");

        List<ChatSummaryResponse> chats = chatService.listChats(adopterId);

        assertEquals(2, chats.size());
        assertEquals(dogOne, chats.get(0).userId());
        assertEquals("Latest from dog one", chats.get(0).lastMessage());
        assertEquals(dogTwo, chats.get(1).userId());
        assertEquals("To dog two", chats.get(1).lastMessage());
        assertEquals(1, chats.get(0).unreadCount());
        assertEquals(0, chats.get(1).unreadCount());
    }
}
