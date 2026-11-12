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
import com.matchme.repository.AdopterCountryRepository;
import com.matchme.repository.AdopterPreferenceRepository;
import com.matchme.repository.AdopterProfileRepository;
import com.matchme.repository.AppUserRepository;
import com.matchme.repository.ConnectionRepository;
import com.matchme.repository.DismissalRepository;
import com.matchme.repository.DogIdealHomeRepository;
import com.matchme.repository.DogProfileRepository;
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
    private final DogProfileRepository dogProfiles;
    private final DogIdealHomeRepository dogIdealHomes;
    private final AdopterProfileRepository adopterProfiles;
    private final AdopterPreferenceRepository adopterPreferences;
    private final AdopterCountryRepository adopterCountries;

    public RecommendationService(AppUserRepository users, DismissalRepository dismissals,
                                 ConnectionRepository connections,
                                 UserService userService, BioService bioService,
                                 DogProfileRepository dogProfiles, DogIdealHomeRepository dogIdealHomes,
                                 AdopterProfileRepository adopterProfiles,
                                 AdopterPreferenceRepository adopterPreferences,
                                 AdopterCountryRepository adopterCountries) {
        this.users = users;
        this.dismissals = dismissals;
        this.connections = connections;
        this.userService = userService;
        this.bioService = bioService;
        this.dogProfiles = dogProfiles;
        this.dogIdealHomes = dogIdealHomes;
        this.adopterProfiles = adopterProfiles;
        this.adopterPreferences = adopterPreferences;
        this.adopterCountries = adopterCountries;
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
            List<DogInput> dogs = allCompleteDogs();
            ids = MatchingEngine.recommendDogs(adopter, dogs, excluded);
        } else {
            DogInput dog = toDog(me);
            List<AdopterInput> adopters = allCompleteAdopters();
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

    List<DogInput> allCompleteDogs() {
        List<AppUser> dogUsers = users.findByRole(Role.DOG.getValue());
        List<Long> ids = dogUsers.stream().map(AppUser::getId).toList();
        java.util.Map<Long, com.matchme.entity.DogProfile> profiles = new java.util.HashMap<>();
        dogProfiles.findByAppUserIdIn(ids).forEach(p -> profiles.put(p.getAppUserId(), p));
        java.util.Map<Long, com.matchme.entity.DogIdealHome> homes = new java.util.HashMap<>();
        dogIdealHomes.findByAppUserIdIn(ids).forEach(h -> homes.put(h.getAppUserId(), h));

        List<DogInput> result = new java.util.ArrayList<>();
        for (AppUser user : dogUsers) {
            com.matchme.entity.DogProfile p = profiles.get(user.getId());
            com.matchme.entity.DogIdealHome h = homes.get(user.getId());
            if (p == null || h == null || !isCompleteDog(user, p, h)) {
                continue;
            }
            result.add(new DogInput(
                    user.getId(), true, p.getAdoptionStatus(), user.getCountry(),
                    p.getSex(), p.getBreed(), p.getSize(), p.getAge(),
                    p.getEnergyLevel(), p.getTemperament(),
                    p.getGoodWithKids(), p.getGoodWithCats(), p.getGoodWithDogs(),
                    h.getNeedsYard(), h.getNeedsExperiencedOwner(), h.getMaxTimeAlone(),
                    h.getNoSmallKids(), h.getOnlyPet()));
        }
        return result;
    }
    List<DogInput> allCompleteDogsOneByOne() {
        return users.findByRole(Role.DOG.getValue()).stream()
                .filter(userService::isComplete)
                .map(this::toDog)
                .toList();
    }

    List<AdopterInput> allCompleteAdopters() {
        List<AppUser> adopterUsers = users.findByRole(Role.ADOPTER.getValue());
        List<Long> ids = adopterUsers.stream().map(AppUser::getId).toList();

        java.util.Map<Long, com.matchme.entity.AdopterProfile> profiles = new java.util.HashMap<>();
        adopterProfiles.findByAppUserIdIn(ids).forEach(p -> profiles.put(p.getAppUserId(), p));
        java.util.Map<Long, com.matchme.entity.AdopterPreference> preferences = new java.util.HashMap<>();
        adopterPreferences.findByAppUserIdIn(ids).forEach(p -> preferences.put(p.getAppUserId(), p));
        java.util.Map<Long, java.util.Set<String>> countries = new java.util.HashMap<>();
        adopterCountries.findByAppUserIdIn(ids).forEach(c ->
                countries.computeIfAbsent(c.getAppUserId(), k -> new java.util.HashSet<>()).add(c.getCountry()));

        List<AdopterInput> result = new java.util.ArrayList<>();
        for (AppUser user : adopterUsers) {
            com.matchme.entity.AdopterProfile p = profiles.get(user.getId());
            com.matchme.entity.AdopterPreference pref = preferences.get(user.getId());
            java.util.Set<String> area = countries.get(user.getId());
            if (p == null || pref == null || area == null || !isCompleteAdopter(user, p, pref)) {
                continue;
            }
            result.add(new AdopterInput(
                    user.getId(), true, java.util.Set.copyOf(area),
                    p.getLivingSpace(), Boolean.TRUE.equals(p.getHasYard()),
                    p.getActivityLevel(), p.getTimeAlone(), p.getExperienceLevel(),
                    p.getChildrenAtHome(), p.getOtherPets(),
                    java.util.Set.copyOf(java.util.Arrays.asList(pref.getWantedSize())),
                    java.util.Set.copyOf(java.util.Arrays.asList(pref.getWantedAgeGroup())),
                    java.util.Set.copyOf(java.util.Arrays.asList(pref.getWantedEnergyLevel())),
                    Boolean.TRUE.equals(pref.getWantedGoodWithCats()),
                    Boolean.TRUE.equals(pref.getWantedGoodWithKids())));
        }
        return result;
    }

    // The same rule as "Profile complete" for an adopter in UserService.isComplete.
    private static boolean isCompleteAdopter(AppUser user, com.matchme.entity.AdopterProfile p,
                                             com.matchme.entity.AdopterPreference pref) {
        return notBlank(p.getAboutMe()) && notBlank(user.getCountry())
                && p.getLivingSpace() != null && p.getHasYard() != null
                && p.getActivityLevel() != null && p.getTimeAlone() != null
                && p.getChildrenAtHome() != null && p.getOtherPets() != null
                && p.getExperienceLevel() != null
                && pref.getWantedSize() != null && pref.getWantedSize().length > 0
                && pref.getWantedAgeGroup() != null && pref.getWantedAgeGroup().length > 0
                && pref.getWantedEnergyLevel() != null && pref.getWantedEnergyLevel().length > 0;
    }

    // The slow way, one adopter at a time. Only used by the test that checks the fast way gives the same result.
    List<AdopterInput> allCompleteAdoptersOneByOne() {
        return users.findByRole(Role.ADOPTER.getValue()).stream()
                .filter(userService::isComplete)
                .map(this::toAdopter)
                .toList();
    }

    // The same rule as "Profile complete" for a dog in UserService.isComplete.
    private static boolean isCompleteDog(AppUser user, com.matchme.entity.DogProfile p,
                                         com.matchme.entity.DogIdealHome h) {
        return notBlank(p.getAboutMe()) && notBlank(user.getCountry())
                && p.getSize() != null && p.getAge() != null && p.getSex() != null
                && p.getBreed() != null && p.getEnergyLevel() != null
                && p.getTemperament() != null && p.getGoodWithKids() != null
                && p.getGoodWithCats() != null && p.getGoodWithDogs() != null
                && p.getAdoptionStatus() != null
                && h.getNeedsYard() != null && h.getNeedsExperiencedOwner() != null
                && h.getMaxTimeAlone() != null && h.getNoSmallKids() != null
                && h.getOnlyPet() != null;
    }

    private static boolean notBlank(String value) {
        return value != null && !value.isBlank();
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