package com.matchme.service;

import com.matchme.dto.ProfileResponse;
import com.matchme.dto.UpdateProfileRequest;
import com.matchme.entity.AdopterProfile;
import com.matchme.entity.AppUser;
import com.matchme.entity.DogProfile;
import com.matchme.enums.Country;
import com.matchme.exception.NotFoundException;
import com.matchme.exception.ValidationException;
import com.matchme.repository.AdopterProfileRepository;
import com.matchme.repository.AppUserRepository;
import com.matchme.repository.DogProfileRepository;
import java.util.Arrays;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProfileService {

    private final AppUserRepository users;
    private final AdopterProfileRepository adopterProfiles;
    private final DogProfileRepository dogProfiles;

    public ProfileService(AppUserRepository users, AdopterProfileRepository adopterProfiles,
                          DogProfileRepository dogProfiles) {
        this.users = users;
        this.adopterProfiles = adopterProfiles;
        this.dogProfiles = dogProfiles;
    }

    @Transactional(readOnly = true)
    public ProfileResponse getProfile(Long id) {
        AppUser user = users.findById(id).orElseThrow(NotFoundException::new);
        return toResponse(user);
    }

    @Transactional
    public ProfileResponse updateProfile(Long id, UpdateProfileRequest request) {
        AppUser user = users.findById(id).orElseThrow(NotFoundException::new);

        boolean validCountry = Arrays.stream(Country.values())
                .anyMatch(c -> c.getValue().equals(request.country()));
        if (!validCountry) {
            throw new ValidationException("country", "Unknown country");
        }

        user.setCountry(request.country());
        String city = request.city();
        user.setCity(city == null || city.isBlank() ? null : city.trim());
        users.save(user);

        if ("adopter".equals(user.getRole())) {
            AdopterProfile profile = adopterProfiles.findByAppUserId(id).orElseGet(() -> {
                AdopterProfile p = new AdopterProfile();
                p.setAppUserId(id);
                return p;
            });
            profile.setAboutMe(request.aboutMe().trim());
            adopterProfiles.save(profile);
        } else {
            DogProfile profile = dogProfiles.findByAppUserId(id).orElseGet(() -> {
                DogProfile p = new DogProfile();
                p.setAppUserId(id);
                return p;
            });
            profile.setAboutMe(request.aboutMe().trim());
            dogProfiles.save(profile);
        }

        return toResponse(user);
    }

    private ProfileResponse toResponse(AppUser user) {
        String aboutMe;
        if ("adopter".equals(user.getRole())) {
            aboutMe = adopterProfiles.findByAppUserId(user.getId())
                    .map(AdopterProfile::getAboutMe).orElse(null);
        } else {
            aboutMe = dogProfiles.findByAppUserId(user.getId())
                    .map(DogProfile::getAboutMe).orElse(null);
        }
        return new ProfileResponse(user.getId(), user.getRole(), aboutMe,
                user.getCountry(), user.getCity());
    }
}