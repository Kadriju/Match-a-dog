package com.matchme.websocket;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import com.matchme.service.JwtService;
import java.lang.reflect.Type;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.messaging.MessageHeaders;
import org.springframework.messaging.converter.StringMessageConverter;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.stomp.StompFrameHandler;
import org.springframework.messaging.simp.stomp.StompHeaders;
import org.springframework.messaging.simp.stomp.StompSession;
import org.springframework.messaging.simp.stomp.StompSessionHandlerAdapter;
import org.springframework.web.socket.WebSocketHttpHeaders;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.messaging.WebSocketStompClient;
import com.matchme.repository.ConnectionRepository;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.util.MimeTypeUtils;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class WebSocketTest {

    private static final long USER_A = 900_001L;
    private static final long USER_B = 900_002L;
    private static final long USER_C = 900_003L;

    @Value("${local.server.port}")
    private int port;

    @Autowired
    private JwtService jwtService;
    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @MockitoBean
    private ConnectionRepository connections;

    private StompSession connect(String cookieValue) throws Exception {
        WebSocketStompClient client = new WebSocketStompClient(new StandardWebSocketClient());
          client.setMessageConverter(new StringMessageConverter() {
            @Override
            protected boolean supportsMimeType(MessageHeaders headers) {
                return true;
            }
        });

        WebSocketHttpHeaders headers = new WebSocketHttpHeaders();
        if (cookieValue != null) {
            headers.add(HttpHeaders.COOKIE, JwtService.COOKIE_NAME + "=" + cookieValue);
        }
        return client.connectAsync("ws://localhost:" + port + "/ws", headers,
                new StompSessionHandlerAdapter() {
                }).get(5, TimeUnit.SECONDS);
    }

    private StompSession connectAs(long userId) throws Exception {
        return connect(jwtService.createToken(userId));
    }

        private BlockingQueue<String> subscribe(StompSession session) {
        return subscribe(session, "/user/queue/messages");
    }

    private BlockingQueue<String> subscribe(StompSession session, String destination) {
        BlockingQueue<String> received = new LinkedBlockingQueue<>();
        session.subscribe(destination, new StompFrameHandler() {
            @Override
            public Type getPayloadType(StompHeaders headers) {
                return String.class;
            }

            @Override
            public void handleFrame(StompHeaders headers, Object payload) {
                received.add((String) payload);
            }
        });
        return received;
    }

    // The browser sends {"userId": 5} to /app/typing, as JSON.
    private void sendTyping(StompSession session, long toUserId) {
        StompHeaders headers = new StompHeaders();
        headers.setDestination("/app/typing");
        headers.setContentType(MimeTypeUtils.APPLICATION_JSON);
        session.send(headers, "{\"userId\":" + toUserId + "}");
    }

    @Test
    void aConnectionWithoutACookieIsRefused() {
        assertThrows(ExecutionException.class, () -> connect(null));
    }

    @Test
    void aConnectionWithAnInvalidCookieIsRefused() {
        assertThrows(ExecutionException.class, () -> connect("not-a-real-token"));
    }

    @Test
    void aLoggedInUserCanConnectAndSubscribe() throws Exception {
        StompSession session = connectAs(USER_A);
        subscribe(session);
        assertTrue(session.isConnected());
        session.disconnect();
    }

    @Test
    void aUserOnlyReceivesMessagesMeantForThem() throws Exception {
        StompSession sessionA = connectAs(USER_A);
        StompSession sessionB = connectAs(USER_B);
        BlockingQueue<String> receivedA = subscribe(sessionA);
        BlockingQueue<String> receivedB = subscribe(sessionB);
        Thread.sleep(500); // the subscriptions are registered a moment after subscribe()

        messagingTemplate.convertAndSendToUser(String.valueOf(USER_A), "/queue/messages", "for A");

        assertEquals("for A", receivedA.poll(5, TimeUnit.SECONDS));
        assertNull(receivedB.poll(1, TimeUnit.SECONDS), "B must not get a message meant for A");

        sessionA.disconnect();
        sessionB.disconnect();
    }

    @Test
    void aTypingEventGoesOnlyToTheConnectedUserItIsMeantFor() throws Exception {
        when(connections.areConnected(USER_A, USER_B)).thenReturn(true);
        StompSession sessionA = connectAs(USER_A);
        StompSession sessionB = connectAs(USER_B);
        StompSession sessionC = connectAs(USER_C);
        BlockingQueue<String> typingA = subscribe(sessionA, "/user/queue/typing");
        BlockingQueue<String> typingB = subscribe(sessionB, "/user/queue/typing");
        BlockingQueue<String> typingC = subscribe(sessionC, "/user/queue/typing");
        Thread.sleep(500); // the subscriptions are registered a moment after subscribe()

        sendTyping(sessionA, USER_B);

        assertEquals("{\"userId\":" + USER_A + "}", typingB.poll(5, TimeUnit.SECONDS));
        assertNull(typingA.poll(1, TimeUnit.SECONDS), "A must not get its own typing event");
        assertNull(typingC.poll(1, TimeUnit.SECONDS), "C must not get a typing event meant for B");

        sessionA.disconnect();
        sessionB.disconnect();
        sessionC.disconnect();
    }

    @Test
    void aTypingEventIsNotPassedOnToAUserWhoIsNotConnected() throws Exception {
        // the mock says "not connected" for A and B
        StompSession sessionA = connectAs(USER_A);
        StompSession sessionB = connectAs(USER_B);
        BlockingQueue<String> typingB = subscribe(sessionB, "/user/queue/typing");
        Thread.sleep(500);

        sendTyping(sessionA, USER_B);

        assertNull(typingB.poll(2, TimeUnit.SECONDS), "B is not connected with A, so B gets nothing");

        sessionA.disconnect();
        sessionB.disconnect();
    }
}
