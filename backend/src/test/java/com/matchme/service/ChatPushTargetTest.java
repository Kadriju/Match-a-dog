package com.matchme.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.matchme.dto.BioRequest;
import com.matchme.dto.MessageResponse;
import com.matchme.dto.Preferences;
import com.matchme.dto.RegisterRequest;
import com.matchme.dto.UpdateProfileRequest;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest
class ChatPushTargetTest {

    @MockitoBean
    private ChatPushService pushService;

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

    @Autowired
    private org.springframework.jdbc.core.JdbcTemplate jdbc;

    @org.junit.jupiter.api.AfterEach
    void removeTheTestUsers() {
        // The test is not @Transactional (the push happens after the commit), so it cleans up itself.
        // Only the users this test made: their e-mails end with @test.example and were made in the last minute.
        String users = "select id from matching.app_user where email like '%@test.example'"
                + " and date_created > now() - interval '1 minute'";
        jdbc.update("delete from matching.chat_message where sender_id in (" + users + ") or receiver_id in (" + users + ")");
        jdbc.update("delete from matching.connection where requester_id in (" + users + ") or receiver_id in (" + users + ")");
        jdbc.update("delete from matching.dismissal where app_user_id in (" + users + ") or dismissed_user_id in (" + users + ")");
        jdbc.update("delete from matching.adopter_country where app_user_id in (" + users + ")");
        jdbc.update("delete from matching.adopter_preference where app_user_id in (" + users + ")");
        jdbc.update("delete from matching.adopter_profile where app_user_id in (" + users + ")");
        jdbc.update("delete from matching.dog_ideal_home where app_user_id in (" + users + ")");
        jdbc.update("delete from matching.dog_profile where app_user_id in (" + users + ")");
        jdbc.update("delete from matching.app_user where id in (" + users + ")");
    }
    
    @Test
    void aSentMessageIsPushedOnlyToTheReceiver() {
        Long sender = adopter();
        Long receiver = dog();
        connectionService.sendRequest(sender, receiver);
        connectionService.accept(receiver, sender);

        chatService.sendMessage(sender, receiver, "Hello!");

        ArgumentCaptor<MessageResponse> message = ArgumentCaptor.forClass(MessageResponse.class);
        verify(pushService).pushMessage(eq(receiver), message.capture());
        assertEquals("Hello!", message.getValue().text());
        assertEquals(sender, message.getValue().senderId());

        // the unread change goes to the receiver too, about the sender, and the count is 1
        verify(pushService).pushUnread(receiver, sender, 1);

        // nothing at all is pushed to the sender
        verify(pushService, never()).pushMessage(eq(sender), any());
        verify(pushService, never()).pushUnread(eq(sender), anyLong(), anyInt());
    }

    @Test
    void readingAChatPushesTheUnreadChangeOnlyToTheReader() {
        Long sender = adopter();
        Long reader = dog();
        connectionService.sendRequest(sender, reader);
        connectionService.accept(reader, sender);
        chatService.sendMessage(sender, reader, "Hello!");

        chatService.markRead(reader, sender);

        // the reader's windows are told the count from the sender is 0
        verify(pushService).pushUnread(reader, sender, 0);
        // the sender is never told anything about the reading
        verify(pushService, never()).pushUnread(eq(sender), anyLong(), eq(0));
    }

    @Test
    void readingWithNothingUnreadPushesNothing() {
        Long adopter = adopter();
        Long dog = dog();
        connectionService.sendRequest(adopter, dog);
        connectionService.accept(dog, adopter);

        chatService.markRead(adopter, dog);

        verify(pushService, never()).pushUnread(anyLong(), anyLong(), anyInt());
    }
}