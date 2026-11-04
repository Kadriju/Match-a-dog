package com.matchme.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.matchme.dto.BioRequest;
import com.matchme.dto.Preferences;
import com.matchme.dto.RegisterRequest;
import com.matchme.dto.UpdateProfileRequest;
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

@SpringBootTest
@Transactional
class ConnectionServiceTest {

    @Autowired
    private AuthService authService;
    @Autowired
    private ProfileService profileService;
    @Autowired
    private BioService bioService;
    @Autowired
    private ConnectionService connectionService;
    @Autowired
    private DismissalRepository dismissals;

    private Long register(String role) {
        String email = role + "-" + UUID.randomUUID() + "@test.example";
        Long id = authService.register(new RegisterRequest(email, "secret123", "Test " + role, role));
        profileService.updateProfile(id, new UpdateProfileRequest("About me", "Estonia", "Tartu"));
        return id;
    }

    // An adopter with a complete profile (fits the dog below).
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

    // A dog with a complete profile (fits the adopter above).
    private Long dog() {
        Long id = register("dog");
        bioService.updateBio(id, new BioRequest(
                null, null, null, null, null, null, null, null, null,
                "medium", 3, "male", "Mixed", "medium", "friendly",
                "yes", "yes", "yes", "available",
                new BioRequest.IdealHome("false", "false", "medium", "no", "no")));
        return id;
    }

    // sending

    @Test
    void aRequestShowsUpForTheReceiverOnly() {
        Long adopter = adopter();
        Long dog = dog();

        connectionService.sendRequest(adopter, dog);

        assertEquals(List.of(adopter), connectionService.incomingRequestIds(dog));
        assertTrue(connectionService.incomingRequestIds(adopter).isEmpty());
        assertTrue(connectionService.connectedIds(adopter).isEmpty());
        assertTrue(connectionService.connectedIds(dog).isEmpty());
    }

    @Test
    void aDuplicateRequestGives409() {
        Long adopter = adopter();
        Long dog = dog();
        connectionService.sendRequest(adopter, dog);

        assertThrows(AlreadyExistsException.class, () -> connectionService.sendRequest(adopter, dog));
    }

    @Test
    void aRequestInTheOppositeDirectionGives409() {
        Long adopter = adopter();
        Long dog = dog();
        connectionService.sendRequest(adopter, dog);

        assertThrows(AlreadyExistsException.class, () -> connectionService.sendRequest(dog, adopter));
    }

    @Test
    void aRequestToAConnectedUserGives409() {
        Long adopter = adopter();
        Long dog = dog();
        connectionService.sendRequest(adopter, dog);
        connectionService.accept(dog, adopter);

        assertThrows(AlreadyExistsException.class, () -> connectionService.sendRequest(adopter, dog));
        assertThrows(AlreadyExistsException.class, () -> connectionService.sendRequest(dog, adopter));
    }

    @Test
    void youCannotSendARequestToYourself() {
        Long adopter = adopter();
        assertThrows(ValidationException.class, () -> connectionService.sendRequest(adopter, adopter));
    }

    @Test
    void anUnknownUserGives404() {
        Long adopter = adopter();
        assertThrows(NotFoundException.class, () -> connectionService.sendRequest(adopter, 999_999_999L));
    }

    @Test
    void aUserTheCallerMayNotSeeGives404() {
        // both exist, but nothing makes them visible to each other: empty profiles
        Long adopter = register("adopter");
        Long dog = register("dog");
        assertThrows(NotFoundException.class, () -> connectionService.sendRequest(adopter, dog));
    }

    @Test
    void twoUsersWithTheSameRoleCannotConnect() {
        Long first = adopter();
        Long second = adopter();
        assertThrows(NotFoundException.class, () -> connectionService.sendRequest(first, second));
    }

    // accepting

    @Test
    void acceptingConnectsBothUsers() {
        Long adopter = adopter();
        Long dog = dog();
        connectionService.sendRequest(adopter, dog);

        connectionService.accept(dog, adopter);

        assertEquals(List.of(dog), connectionService.connectedIds(adopter));
        assertEquals(List.of(adopter), connectionService.connectedIds(dog));
        assertTrue(connectionService.incomingRequestIds(dog).isEmpty());
    }

    @Test
    void onlyTheReceiverCanAccept() {
        Long adopter = adopter();
        Long dog = dog();
        connectionService.sendRequest(adopter, dog);

        assertThrows(NotFoundException.class, () -> connectionService.accept(adopter, dog));
        assertTrue(connectionService.connectedIds(adopter).isEmpty());
    }

    @Test
    void acceptingWithoutARequestGives404() {
        Long adopter = adopter();
        Long dog = dog();
        assertThrows(NotFoundException.class, () -> connectionService.accept(dog, adopter));
    }

    // rejecting

    @Test
    void rejectingDeletesTheRequestAndHidesTheUsersFromEachOther() {
        Long adopter = adopter();
        Long dog = dog();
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
        Long adopter = adopter();
        Long dog = dog();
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
        Long adopter = adopter();
        Long dog = dog();
        assertThrows(NotFoundException.class, () -> connectionService.disconnect(adopter, dog));

        // a pending request is not a connection
        connectionService.sendRequest(adopter, dog);
        assertThrows(NotFoundException.class, () -> connectionService.disconnect(adopter, dog));
        assertFalse(dismissals.existsByAppUserIdAndDismissedUserId(adopter, dog));
    }
}