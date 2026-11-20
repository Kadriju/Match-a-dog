package com.matchme.service;

import com.matchme.dto.OnlineResponse;
import com.matchme.repository.ConnectionRepository;
import java.security.Principal;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

/**
 * Listens to WebSocket connects and disconnects, keeps PresenceService up to date,
 * and tells the related users when someone comes online or goes offline.
 */
@Component
public class PresenceListener {

    private final PresenceService presence;
    private final ConnectionRepository connections;
    private final SimpMessagingTemplate messagingTemplate;

    public PresenceListener(PresenceService presence, ConnectionRepository connections,
                            SimpMessagingTemplate messagingTemplate) {
        this.presence = presence;
        this.connections = connections;
        this.messagingTemplate = messagingTemplate;
    }

    @EventListener
    public void onConnected(SessionConnectedEvent event) {
        Principal user = event.getUser();
        String sessionId = SimpMessageHeaderAccessor.getSessionId(event.getMessage().getHeaders());
        if (user == null || sessionId == null) {
            return;
        }
        Long userId = Long.valueOf(user.getName());
        if (presence.connected(userId, sessionId)) {
            tellRelatedUsers(userId, true);
        }
    }

    @EventListener
    public void onDisconnected(SessionDisconnectEvent event) {
        Principal user = event.getUser();
        if (user == null) {
            return;
        }
        Long userId = Long.valueOf(user.getName());
        if (presence.disconnected(userId, event.getSessionId())) {
            tellRelatedUsers(userId, false);
        }
    }

    // Only users with a connection or a request with this user get the change, on
    // /user/queue/online. Others see the status when they open the profile.
    private void tellRelatedUsers(Long userId, boolean online) {
        OnlineResponse change = new OnlineResponse(userId, online);
        for (Long otherId : connections.findRelatedUserIds(userId)) {
            messagingTemplate.convertAndSendToUser(String.valueOf(otherId), "/queue/online", change);
        }
    }
}