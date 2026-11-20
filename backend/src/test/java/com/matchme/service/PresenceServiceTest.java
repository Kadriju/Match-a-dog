package com.matchme.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PresenceServiceTest {

    private final PresenceService presence = new PresenceService();

    @Test
    void aUserWithoutOpenTabsIsOffline() {
        assertFalse(presence.isOnline(1L));
    }

    @Test
    void theFirstTabMakesTheUserOnline() {
        assertTrue(presence.connected(1L, "tab-1"), "first tab: came online");
        assertTrue(presence.isOnline(1L));
    }

    @Test
    void aSecondTabIsNotReportedAgain() {
        presence.connected(1L, "tab-1");
        assertFalse(presence.connected(1L, "tab-2"), "already online");
    }

    @Test
    void closingOneOfTwoTabsKeepsTheUserOnline() {
        presence.connected(1L, "tab-1");
        presence.connected(1L, "tab-2");
        assertFalse(presence.disconnected(1L, "tab-1"));
        assertTrue(presence.isOnline(1L));
    }

    @Test
    void closingTheLastTabMakesTheUserOffline() {
        presence.connected(1L, "tab-1");
        assertTrue(presence.disconnected(1L, "tab-1"), "last tab: went offline");
        assertFalse(presence.isOnline(1L));
    }

    @Test
    void theSameDisconnectTwiceIsIgnored() {
        presence.connected(1L, "tab-1");
        presence.disconnected(1L, "tab-1");
        assertFalse(presence.disconnected(1L, "tab-1"));
    }

    @Test
    void usersDoNotAffectEachOther() {
        presence.connected(1L, "tab-1");
        assertFalse(presence.isOnline(2L));
    }
}