package com.matchme.service;

import com.matchme.dto.AdopterBioResponse;
import com.matchme.dto.BioResponse;
import com.matchme.dto.DogBioResponse;
import com.matchme.dto.MeResponse;
import com.matchme.dto.Preferences;
import com.matchme.dto.ProfileResponse;
import com.matchme.dto.UpdateMeRequest;
import com.matchme.dto.UserResponse;
import com.matchme.entity.AppUser;
import com.matchme.exception.NotFoundException;
import com.matchme.repository.AppUserRepository;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final AppUserRepository users;
    private final ProfileService profileService;
    private final BioService bioService;

    public UserService(AppUserRepository users, ProfileService profileService, BioService bioService) {
        this.users = users;
        this.profileService = profileService;
        this.bioService = bioService;
    }

    public UserResponse getUser(Long id) {
        AppUser user = users.findById(id).orElseThrow(NotFoundException::new);
        return new UserResponse(user.getId(), user.getName(), user.getPictureUrl());
    }

    public MeResponse getMe(Long id) {
        return toMe(users.findById(id).orElseThrow(NotFoundException::new));
    }

    public MeResponse updateMe(Long id, UpdateMeRequest request) {
        AppUser user = users.findById(id).orElseThrow(NotFoundException::new);
        user.setName(request.name().trim());
        return toMe(users.save(user));
    }

    private MeResponse toMe(AppUser user) {
        return new MeResponse(user.getId(), user.getName(), user.getPictureUrl(),
                user.getEmail(), user.getRole(), isComplete(user));
    }

    private boolean isComplete(AppUser user) {
        ProfileResponse profile = profileService.getProfile(user.getId());
        if (blank(profile.aboutMe()) || blank(profile.country())) {
            return false;
        }

        BioResponse bio = bioService.getBio(user.getId());
        if (bio instanceof AdopterBioResponse a) {
            Preferences p = a.preferences();
            return a.livingSpace() != null
                    && a.hasYard() != null
                    && a.activityLevel() != null
                    && a.timeAlone() != null
                    && a.childrenAtHome() != null
                    && a.otherPets() != null
                    && a.experienceLevel() != null
                    && p != null
                    && !p.wantedSizes().isEmpty()
                    && !p.wantedAgeGroups().isEmpty()
                    && !p.wantedEnergyLevels().isEmpty()
                    && !a.adoptionCountries().isEmpty();
        }
        if (bio instanceof DogBioResponse d) {
            DogBioResponse.IdealHome h = d.idealHome();
            return d.size() != null
                    && d.age() != null
                    && d.sex() != null
                    && d.breed() != null
                    && d.energyLevel() != null
                    && d.temperament() != null
                    && d.goodWithKids() != null
                    && d.goodWithCats() != null
                    && d.goodWithDogs() != null
                    && d.adoptionStatus() != null
                    && h != null
                    && h.needsYard() != null
                    && h.needsExperiencedOwner() != null
                    && h.maxTimeAlone() != null
                    && h.noSmallKids() != null
                    && h.onlyPet() != null;
        }
        return false;
    }

    private static boolean blank(String value) {
        return value == null || value.isBlank();
    }
}