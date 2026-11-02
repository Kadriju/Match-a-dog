package com.matchme.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.matchme.dto.RegisterRequest;
import com.matchme.exception.AlreadyExistsException;
import com.matchme.exception.NotFoundException;
import com.matchme.exception.ValidationException;
import com.matchme.repository.DismissalRepository;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

// Goes through the real service and the database. Everything is rolled back after each test.
@SpringBootTest
@Transactional
class ConnectionServiceTest {

    @Autowired
    private AuthService authService;
    @Autowired
    private ConnectionService connectionService;
    @Autowired
    private DismissalRepository dismissals;

    private Long user(String role) {
        String email = role + "-" + UUID.randomUUID() + "@test.example";
        return authService.register(new RegisterRequest(email, "secret123", "Test " + role, role));
    }

    // sending

    @Test
    void aRequestShowsUpForTheReceiverOnly() {
        Long adopter = user("adopter");
        Long dog = user("dog");

        connectionService.sendRequest(adopter, dog);

        assertEquals(List.of(adopter), connectionService.incomingRequestIds(dog));
        assertTrue(connectionService.incomingRequestIds(adopter).isEmpty());
        assertTrue(connectionService.connectedIds(adopter).isEmpty());
        assertTrue(connectionService.connectedIds(dog).isEmpty());
    }

    @Test
    void aDuplicateRequestGives409() {
        Long adopter = user("adopter");
        Long dog = user("dog");
        connectionService.sendRequest(adopter, dog);

        assertThrows(AlreadyExistsException.class, () -> connectionService.sendRequest(adopter, dog));
    }

    @Test
    void aRequestInTheOppositeDirectionGives409() {
        Long adopter = user("adopter");
        Long dog = user("dog");
        connectionService.sendRequest(adopter, dog);

        assertThrows(AlreadyExistsException.class, () -> connectionService.sendRequest(dog, adopter));
    }

    @Test
    void aRequestToAConnectedUserGives409() {
        Long adopter = user("adopter");
        Long dog = user("dog");
        connectionService.sendRequest(adopter, dog);
        connectionService.accept(dog, adopter);

        assertThrows(AlreadyExistsException.class, () -> connectionService.sendRequest(adopter, dog));
        assertThrows(AlreadyExistsException.class, () -> connectionService.sendRequest(dog, adopter));
    }

    @Test
    void youCannotSendARequestToYourself() {
        Long adopter = user("adopter");
        assertThrows(ValidationException.class, () -> connectionService.sendRequest(adopter, adopter));
    }

    @Test
    void anUnknownUserGives404() {
        Long adopter = user("adopter");
        assertThrows(NotFoundException.class, () -> connectionService.sendRequest(adopter, 999_999_999L));
    }

    @Test
    void twoUsersWithTheSameRoleCannotConnect() {
        Long first = user("adopter");
        Long second = user("adopter");
        assertThrows(NotFoundException.class, () -> connectionService.sendRequest(first, second));
    }

    // accepting

    @Test
    void acceptingConnectsBothUsers() {
        Long adopter = user("adopter");
        Long dog = user("dog");
        connectionService.sendRequest(adopter, dog);

        connectionService.accept(dog, adopter);

        assertEquals(List.of(dog), connectionService.connectedIds(adopter));
        assertEquals(List.of(adopter), connectionService.connectedIds(dog));
        assertTrue(connectionService.incomingRequestIds(dog).isEmpty());
    }

    @Test
    void onlyTheReceiverCanAccept() {
        Long adopter = user("adopter");
        Long dog = user("dog");
        connectionService.sendRequest(adopter, dog);

        assertThrows(NotFoundException.class, () -> connectionService.accept(adopter, dog));
        assertTrue(connectionService.connectedIds(adopter).isEmpty());
    }

    @Test
    void acceptingWithoutARequestGives404() {
        Long adopter = user("adopter");
        Long dog = user("dog");
        assertThrows(NotFoundException.class, () -> connectionService.accept(dog, adopter));
    }

    // rejecting

    @Test
    void rejectingDeletesTheRequestAndHidesTheUsersFromEachOther() {
        Long adopter = user("adopter");
        Long dog = user("dog");
        connectionService.sendRequest(adopter, dog);

        connectionService.reject(dog, adopter);

        assertTrue(connectionService.incomingRequestIds(dog).isEmpty());
        assertTrue(connectionService.connectedIds(dog).isEmpty());
        assertTrue(dismissals.existsByAppUserIdAndDismissedUserId(dog, adopter));
        assertTrue(dismissals.existsByAppUserIdAndDismissedUserId(adopter, dog));
        assertThrows(NotFoundException.class, () -> connectionService.reject(dog, adopter));
    }

    // disconnecting

    @Test
    void disconnectingRemovesTheConnectionAndHidesTheUsersFromEachOther() {
        Long adopter = user("adopter");
        Long dog = user("dog");
        connectionService.sendRequest(adopter, dog);
        connectionService.accept(dog, adopter);

        connectionService.disconnect(adopter, dog);

        assertTrue(connectionService.connectedIds(adopter).isEmpty());
        assertTrue(connectionService.connectedIds(dog).isEmpty());
        assertTrue(dismissals.existsByAppUserIdAndDismissedUserId(adopter, dog));
        assertTrue(dismissals.existsByAppUserIdAndDismissedUserId(dog, adopter));
    }

    @Test
    void disconnectingWhenNotConnectedGives404() {
        Long adopter = user("adopter");
        Long dog = user("dog");
        assertThrows(NotFoundException.class, () -> connectionService.disconnect(adopter, dog));

        // a pending request is not a connection
        connectionService.sendRequest(adopter, dog);
        assertThrows(NotFoundException.class, () -> connectionService.disconnect(adopter, dog));
        assertFalse(dismissals.existsByAppUserIdAndDismissedUserId(adopter, dog));
    }
}