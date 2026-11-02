package com.matchme.service;

import com.matchme.dto.AdopterBioResponse;
import com.matchme.dto.DogBioResponse;
import com.matchme.dto.Preferences;
import com.matchme.entity.AppUser;
import com.matchme.enums.Role;
import com.matchme.exception.NotFoundException;
import com.matchme.matching.AdopterInput;
import com.matchme.matching.DogInput;
import com.matchme.matching.MatchingEngine;
import com.matchme.repository.AppUserRepository;
import com.matchme.repository.ConnectionRepository;
import com.matchme.repository.DismissalRepository;
import com.matchme.rules.SchoolRules;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RecommendationService {

    private final AppUserRepository users;
    private final DismissalRepository dismissals;
    private final ConnectionRepository connections;
    private final UserService userService;
    private final BioService bioService;

    public RecommendationService(AppUserRepository users, DismissalRepository dismissals,
                                 ConnectionRepository connections,
                                 UserService userService, BioService bioService) {
        this.users = users;
        this.dismissals = dismissals;
        this.connections = connections;
        this.userService = userService;
        this.bioService = bioService;
    }

    /** Ids of the best matches, best first, at most 10. Empty until the profile is complete. */
    @Transactional(readOnly = true)
    public List<Long> recommend(Long userId) {
        AppUser me = users.findById(userId).orElseThrow(NotFoundException::new);
        if (!userService.isComplete(me)) {
            return List.of();
        }
        // never dismissed users, and never users who are connected or have a pending request
        Set<Long> excluded = new HashSet<>(dismissals.findDismissedUserIds(userId));
        excluded.addAll(connections.findRelatedUserIds(userId));

        List<Long> ids;
        if (Role.ADOPTER.getValue().equals(me.getRole())) {
            AdopterInput adopter = toAdopter(me);
            List<DogInput> dogs = users.findByRole(Role.DOG.getValue()).stream()
                    .filter(userService::isComplete)
                    .map(this::toDog)
                    .toList();
            ids = MatchingEngine.recommendDogs(adopter, dogs, excluded);
        } else {
            DogInput dog = toDog(me);
            List<AdopterInput> adopters = users.findByRole(Role.ADOPTER.getValue()).stream()
                    .filter(userService::isComplete)
                    .map(this::toAdopter)
                    .toList();
            ids = MatchingEngine.recommendAdopters(dog, adopters, excluded);
        }
        return SchoolRules.limit(ids);
    }

    // Only called for complete profiles, so the values are filled in.
    private AdopterInput toAdopter(AppUser user) {
        AdopterBioResponse bio = (AdopterBioResponse) bioService.getBio(user.getId());
        Preferences p = bio.preferences();
        return new AdopterInput(
                user.getId(), true,
                Set.copyOf(bio.adoptionCountries()),
                bio.livingSpace(),
                Boolean.TRUE.equals(bio.hasYard()),
                bio.activityLevel(), bio.timeAlone(), bio.experienceLevel(),
                bio.childrenAtHome(), bio.otherPets(),
                Set.copyOf(p.wantedSizes()),
                Set.copyOf(p.wantedAgeGroups()),
                Set.copyOf(p.wantedEnergyLevels()),
                Boolean.TRUE.equals(p.wantedGoodWithCats()),
                Boolean.TRUE.equals(p.wantedGoodWithKids()));
    }

    private DogInput toDog(AppUser user) {
        DogBioResponse bio = (DogBioResponse) bioService.getBio(user.getId());
        DogBioResponse.IdealHome home = bio.idealHome();
        return new DogInput(
                user.getId(), true, bio.adoptionStatus(), user.getCountry(),
                bio.sex(), bio.breed(), bio.size(), bio.age(),
                bio.energyLevel(), bio.temperament(),
                bio.goodWithKids(), bio.goodWithCats(), bio.goodWithDogs(),
                home.needsYard(), home.needsExperiencedOwner(), home.maxTimeAlone(),
                home.noSmallKids(), home.onlyPet());
    }
}