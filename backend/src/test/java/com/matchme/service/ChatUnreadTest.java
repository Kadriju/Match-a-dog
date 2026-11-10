package com.matchme.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.matchme.dto.BioRequest;
import com.matchme.dto.Preferences;
import com.matchme.dto.RegisterRequest;
import com.matchme.dto.UpdateProfileRequest;
import com.matchme.exception.NotFoundException;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class ChatUnreadTest {

    @Autowired
    private AuthService authService;
    @Autowired
    private ProfileService profileService;
    @Autowired
    private BioService bioService;
    @Autowired
    private ConnectionService connectionService;
    @Autowired
    private ChatService chatService;

    private Long register(String role) {
        String email = role + "-" + UUID.randomUUID() + "@test.example";
        Long id = authService.register(new RegisterRequest(email, "secret123", "Test " + role, role));
        profileService.updateProfile(id, new UpdateProfileRequest("About me", "Estonia", "Tartu"));
        return id;
    }

    private Long adopter() {
        Long id = register("adopter");
        Preferences preferences = new Preferences(
                List.of("medium"), List.of("2_5"), List.of("medium"), false, false);
        bioService.updateBio(id, new BioRequest(
                "house", true, "medium", "short", "none", "none", "some",
                preferences, List.of("Estonia"),
                null, null, null, null, null, null, null, null, null, null, null));
        return id;
    }

    private Long dog() {
        Long id = register("dog");
        bioService.updateBio(id, new BioRequest(
                null, null, null, null, null, null, null, null, null,
                "medium", 3, "male", "Mixed", "medium", "friendly",
                "yes", "yes", "yes", "available",
                new BioRequest.IdealHome("false", "false", "medium", "no", "no")));
        return id;
    }

    private void connect(Long adopter, Long dog) {
        connectionService.sendRequest(adopter, dog);
        connectionService.accept(dog, adopter);
    }

    @Test
    void theUnreadCountGoesUpWithEveryNewMessageAndBackToZeroAfterReading() {
        Long sender = adopter();
        Long receiver = dog();
        connect(sender, receiver);

        chatService.sendMessage(sender, receiver, "One");
        chatService.sendMessage(sender, receiver, "Two");
        chatService.sendMessage(sender, receiver, "Three");

        assertEquals(3, chatService.listChats(receiver).get(0).unreadCount());

        chatService.markRead(receiver, sender);

        assertEquals(0, chatService.listChats(receiver).get(0).unreadCount());
        assertEquals(0, chatService.unreadFrom(receiver, sender));
    }

    @Test
    void theSenderOwnMessagesAreNeverUnreadForTheSender() {
        Long sender = adopter();
        Long receiver = dog();
        connect(sender, receiver);

        chatService.sendMessage(sender, receiver, "Hello");

        assertEquals(0, chatService.listChats(sender).get(0).unreadCount());
        assertEquals(1, chatService.listChats(receiver).get(0).unreadCount());
    }

    @Test
    void readingOnlyClearsTheMessagesFromThatUser() {
        Long dogOne = dog();
        Long dogTwo = dog();
        Long reader = adopter();
        connect(reader, dogOne);
        connect(reader, dogTwo);

        chatService.sendMessage(dogOne, reader, "From one");
        chatService.sendMessage(dogTwo, reader, "From two");

        chatService.markRead(reader, dogOne);

        assertEquals(0, chatService.unreadFrom(reader, dogOne));
        assertEquals(1, chatService.unreadFrom(reader, dogTwo));
    }

    @Test
    void readingAChatThereWasNothingToReadIsFine() {
        Long adopter = adopter();
        Long dog = dog();
        connect(adopter, dog);

        chatService.markRead(adopter, dog);

        assertEquals(0, chatService.unreadFrom(adopter, dog));
    }

    @Test
    void readingAChatWithAUserYouAreNotConnectedToGives404() {
        Long adopter = adopter();
        Long dog = dog();

        assertThrows(NotFoundException.class, () -> chatService.markRead(adopter, dog));
    }
}
