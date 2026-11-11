package com.matchme.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.matchme.dto.BioRequest;
import com.matchme.dto.Preferences;
import com.matchme.dto.RegisterRequest;
import com.matchme.dto.UpdateProfileRequest;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

/**
 * Goes through the real services and the database, so it checks that the values saved
 * in the tables ("medium", "first_dog", ...) are the ones the matching engine understands.
 * Everything is rolled back after the test.
 */
@SpringBootTest
@Transactional
class RecommendationServiceTest {

    @Autowired
    private AuthService authService;
    @Autowired
    private ProfileService profileService;
    @Autowired
    private BioService bioService;
    @Autowired
    private RecommendationService recommendationService;
    @Autowired
    private ConnectionService connectionService;

    private Long register(String role) {
        String email = role + "-" + UUID.randomUUID() + "@test.example";
        Long id = authService.register(new RegisterRequest(email, "secret123", "Test " + role, role));
        profileService.updateProfile(id, new UpdateProfileRequest("About me", "Estonia", "Tartu"));
        return id;
    }

    private Long savedAdopter() {
        Long id = register("adopter");
        Preferences preferences = new Preferences(
                List.of("medium"), List.of("2_5"), List.of("medium"), false, false);
        bioService.updateBio(id, new BioRequest(
                "house", true, "medium", "short", "none", "none", "some",
                preferences, List.of("Estonia"),
                null, null, null, null, null, null, null, null, null, null, null));
        return id;
    }

    private Long savedDog() {
        Long id = register("dog");
        bioService.updateBio(id, new BioRequest(
                null, null, null, null, null, null, null, null, null,
                "medium", 3, "male", "Mixed", "medium", "friendly",
                "yes", "yes", "yes", "available",
                new BioRequest.IdealHome("false", "false", "medium", "no", "no")));
        return id;
    }

    @Test
    void savedAdopterAndDogRecommendEachOther() {
        Long adopterId = savedAdopter();
        Long dogId = savedDog();

        assertTrue(recommendationService.recommend(adopterId).contains(dogId),
                "the adopter should get the dog");
        assertTrue(recommendationService.recommend(dogId).contains(adopterId),
                "the dog should get the adopter");
    }

    @Test
    void anIncompleteProfileGetsAnEmptyList() {
        Long id = authService.register(new RegisterRequest(
                "empty-" + UUID.randomUUID() + "@test.example", "secret123", "Empty", "adopter"));
        assertTrue(recommendationService.recommend(id).isEmpty());
    }

    @Test
    void aPendingRequestHidesTheUsersFromEachOther() {
        Long adopterId = savedAdopter();
        Long dogId = savedDog();
        assertTrue(recommendationService.recommend(adopterId).contains(dogId));

        connectionService.sendRequest(adopterId, dogId);

        assertFalse(recommendationService.recommend(adopterId).contains(dogId));
        assertFalse(recommendationService.recommend(dogId).contains(adopterId));
    }

    @Test
    void connectedUsersAreNotRecommended() {
        Long adopterId = savedAdopter();
        Long dogId = savedDog();
        connectionService.sendRequest(adopterId, dogId);
        connectionService.accept(dogId, adopterId);

        assertFalse(recommendationService.recommend(adopterId).contains(dogId));
        assertFalse(recommendationService.recommend(dogId).contains(adopterId));
    }

    @Test
    void afterADisconnectNeitherUserSeesTheOther() {
        Long adopterId = savedAdopter();
        Long dogId = savedDog();
        connectionService.sendRequest(adopterId, dogId);
        connectionService.accept(dogId, adopterId);

        connectionService.disconnect(adopterId, dogId);

        assertFalse(recommendationService.recommend(adopterId).contains(dogId));
        assertFalse(recommendationService.recommend(dogId).contains(adopterId));
    }

    @Test
    void afterARejectNeitherUserSeesTheOther() {
        Long adopterId = savedAdopter();
        Long dogId = savedDog();
        connectionService.sendRequest(adopterId, dogId);

        connectionService.reject(dogId, adopterId);

        assertFalse(recommendationService.recommend(adopterId).contains(dogId));
        assertFalse(recommendationService.recommend(dogId).contains(adopterId));
    }

    @Test
    void theFastWayOfLoadingDogsGivesExactlyTheSameResultAsOneByOne() {
        List<com.matchme.matching.DogInput> fast = recommendationService.allCompleteDogs();
        List<com.matchme.matching.DogInput> slow = recommendationService.allCompleteDogsOneByOne();

        // same dogs, whatever the order
        java.util.Comparator<com.matchme.matching.DogInput> byId =
                java.util.Comparator.comparingLong(com.matchme.matching.DogInput::id);
        List<com.matchme.matching.DogInput> fastSorted = fast.stream().sorted(byId).toList();
        List<com.matchme.matching.DogInput> slowSorted = slow.stream().sorted(byId).toList();

        org.junit.jupiter.api.Assertions.assertEquals(slowSorted, fastSorted);
    }

    @Test
    void theFastWayOfLoadingAdoptersGivesExactlyTheSameResultAsOneByOne() {
        List<com.matchme.matching.AdopterInput> fast = recommendationService.allCompleteAdopters();
        List<com.matchme.matching.AdopterInput> slow = recommendationService.allCompleteAdoptersOneByOne();

        // same adopters, whatever the order
        java.util.Comparator<com.matchme.matching.AdopterInput> byId =
                java.util.Comparator.comparingLong(com.matchme.matching.AdopterInput::id);
        List<com.matchme.matching.AdopterInput> fastSorted = fast.stream().sorted(byId).toList();
        List<com.matchme.matching.AdopterInput> slowSorted = slow.stream().sorted(byId).toList();

        org.junit.jupiter.api.Assertions.assertEquals(slowSorted, fastSorted);
    }
}