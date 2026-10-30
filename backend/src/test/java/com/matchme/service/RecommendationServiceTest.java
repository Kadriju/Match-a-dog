package com.matchme.service;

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
}