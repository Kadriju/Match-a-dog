package com.matchme.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
class VisibilityServiceTest {

    @Autowired
    private AuthService authService;
    @Autowired
    private ProfileService profileService;
    @Autowired
    private BioService bioService;
    @Autowired
    private ConnectionService connectionService;
    @Autowired
    private DismissalService dismissalService;
    @Autowired
    private VisibilityService visibilityService;

    private Long register(String role) {
        String email = role + "-" + UUID.randomUUID() + "@test.example";
        return authService.register(new RegisterRequest(email, "secret123", "Test " + role, role));
    }

    private Long complete(Long id) {
        profileService.updateProfile(id, new UpdateProfileRequest("About me", "Estonia", "Tartu"));
        return id;
    }

    // An adopter with a complete profile (fits the dog below).
    private Long adopter() {
        Long id = complete(register("adopter"));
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
        Long id = complete(register("dog"));
        bioService.updateBio(id, new BioRequest(
                null, null, null, null, null, null, null, null, null,
                "medium", 3, "male", "Mixed", "medium", "friendly",
                "yes", "yes", "yes", "available",
                new BioRequest.IdealHome("false", "false", "medium", "no", "no")));
        return id;
    }

    // allowed

    @Test
    void anOwnProfileIsVisible() {
        Long adopter = register("adopter");
        assertTrue(visibilityService.canSee(adopter, adopter));
    }

    @Test
    void aRecommendedUserIsVisible() {
        Long adopter = adopter();
        Long dog = dog();
        assertTrue(visibilityService.canSee(adopter, dog));
        assertTrue(visibilityService.canSee(dog, adopter));
    }

    @Test
    void aPendingRequestMakesTheUsersVisibleInBothDirections() {
        Long adopter = adopter();
        Long dog = dog();
        connectionService.sendRequest(adopter, dog);

        assertTrue(visibilityService.canSee(adopter, dog));
        assertTrue(visibilityService.canSee(dog, adopter));
    }

    @Test
    void connectedUsersAreVisible() {
        Long adopter = adopter();
        Long dog = dog();
        connectionService.sendRequest(adopter, dog);
        connectionService.accept(dog, adopter);

        assertTrue(visibilityService.canSee(adopter, dog));
        assertTrue(visibilityService.canSee(dog, adopter));
    }

    // hidden

    @Test
    void anUnrelatedUserIsHidden() {
        // both exist, but empty profiles: not recommended, no request, not connected
        Long adopter = register("adopter");
        Long dog = register("dog");

        assertFalse(visibilityService.canSee(adopter, dog));
        assertThrows(NotFoundException.class, () -> visibilityService.requireVisible(adopter, dog));
    }

    @Test
    void aDismissedUserIsHidden() {
        Long adopter = adopter();
        Long dog = dog();
        assertTrue(visibilityService.canSee(adopter, dog));

        dismissalService.dismiss(adopter, dog);

        assertFalse(visibilityService.canSee(adopter, dog));
    }

    @Test
    void afterADisconnectTheUsersAreHidden() {
        Long adopter = adopter();
        Long dog = dog();
        connectionService.sendRequest(adopter, dog);
        connectionService.accept(dog, adopter);

        connectionService.disconnect(adopter, dog);

        assertFalse(visibilityService.canSee(adopter, dog));
        assertFalse(visibilityService.canSee(dog, adopter));
    }

    // unknown

    @Test
    void anUnknownIdLooksExactlyLikeAHiddenOne() {
        Long adopter = register("adopter");
        Long hidden = register("dog");

        NotFoundException unknown = assertThrows(NotFoundException.class,
                () -> visibilityService.requireVisible(adopter, 999_999_999L));
        NotFoundException notAllowed = assertThrows(NotFoundException.class,
                () -> visibilityService.requireVisible(adopter, hidden));

        // the same exception and the same message: nobody can tell the two apart
        assertTrue(unknown.getClass() == notAllowed.getClass());
        assertTrue(unknown.getMessage().equals(notAllowed.getMessage()));
    }

    @Test
    void aVisibleUserDoesNotThrow() {
        Long adopter = adopter();
        Long dog = dog();
        assertDoesNotThrow(() -> visibilityService.requireVisible(adopter, dog));
    }

     @Test
    void dismissingTheSameUserTwiceSucceedsBothTimes() {
        Long adopter = adopter();
        Long dog = dog();

        dismissalService.dismiss(adopter, dog);
        // the dog is hidden now, but a repeated dismissal has already done its job
        assertDoesNotThrow(() -> dismissalService.dismiss(adopter, dog));

        assertFalse(visibilityService.canSee(adopter, dog));
    }
}