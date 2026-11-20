package com.matchme.service;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;

/**
 * Remembers who is online right now. A user is online while at least one of their
 * browser tabs has an open WebSocket connection. Kept in memory only, nothing is saved.
 */
@Service
public class PresenceService {

    // user id -> the ids of that user's open WebSocket sessions (one per tab)
    private final Map<Long, Set<String>> sessions = new HashMap<>();

    /** A session opened. Returns true when the user just came online (their first tab). */
    public synchronized boolean connected(Long userId, String sessionId) {
        Set<String> userSessions = sessions.computeIfAbsent(userId, id -> new HashSet<>());
        boolean cameOnline = userSessions.isEmpty();
        userSessions.add(sessionId);
        return cameOnline;
    }

    /** A session closed. Returns true when the user just went offline (their last tab closed). */
    public synchronized boolean disconnected(Long userId, String sessionId) {
        Set<String> userSessions = sessions.get(userId);
       
        if (userSessions == null || !userSessions.remove(sessionId)) {
            return false;
        }
        if (userSessions.isEmpty()) {
            sessions.remove(userId);
            return true;
        }
        return false;
    }

    public synchronized boolean isOnline(Long userId) {
        return sessions.containsKey(userId);
    }
}