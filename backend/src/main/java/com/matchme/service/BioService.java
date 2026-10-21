package com.matchme.service;

import com.matchme.dto.AdopterBioResponse;
import com.matchme.dto.BioRequest;
import com.matchme.dto.BioResponse;
import com.matchme.dto.Preferences;
import com.matchme.entity.AdopterCountry;
import com.matchme.entity.AdopterPreference;
import com.matchme.entity.AdopterProfile;
import com.matchme.entity.AppUser;
import com.matchme.enums.ActivityLevel;
import com.matchme.enums.AgeGroup;
import com.matchme.enums.ChildrenAtHome;
import com.matchme.enums.Country;
import com.matchme.enums.EnergyLevel;
import com.matchme.enums.ExperienceLevel;
import com.matchme.enums.LivingSpace;
import com.matchme.enums.OtherPets;
import com.matchme.enums.Size;
import com.matchme.enums.TimeAlone;
import com.matchme.exception.NotFoundException;
import com.matchme.exception.ValidationException;
import com.matchme.repository.AdopterCountryRepository;
import com.matchme.repository.AdopterPreferenceRepository;
import com.matchme.repository.AdopterProfileRepository;
import com.matchme.repository.AppUserRepository;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BioService {

    private static final Set<String> LIVING_SPACE = values(LivingSpace.values(), LivingSpace::getValue);
    private static final Set<String> ACTIVITY_LEVEL = values(ActivityLevel.values(), ActivityLevel::getValue);
    private static final Set<String> TIME_ALONE = values(TimeAlone.values(), TimeAlone::getValue, "unknown");
    private static final Set<String> CHILDREN_AT_HOME = values(ChildrenAtHome.values(), ChildrenAtHome::getValue);
    private static final Set<String> OTHER_PETS = values(OtherPets.values(), OtherPets::getValue);
    private static final Set<String> EXPERIENCE_LEVEL = values(ExperienceLevel.values(), ExperienceLevel::getValue);
    private static final Set<String> SIZE = values(Size.values(), Size::getValue);
    private static final Set<String> AGE_GROUP = values(AgeGroup.values(), AgeGroup::getValue);
    private static final Set<String> ENERGY_LEVEL = values(EnergyLevel.values(), EnergyLevel::getValue, "unknown");
    private static final Set<String> COUNTRY = values(Country.values(), Country::getValue);

    private final AppUserRepository users;
    private final AdopterProfileRepository adopterProfiles;
    private final AdopterPreferenceRepository adopterPreferences;
    private final AdopterCountryRepository adopterCountries;

    public BioService(AppUserRepository users, AdopterProfileRepository adopterProfiles,
                      AdopterPreferenceRepository adopterPreferences,
                      AdopterCountryRepository adopterCountries) {
        this.users = users;
        this.adopterProfiles = adopterProfiles;
        this.adopterPreferences = adopterPreferences;
        this.adopterCountries = adopterCountries;
    }

    @Transactional(readOnly = true)
    public BioResponse getBio(Long id) {
        AppUser user = users.findById(id).orElseThrow(NotFoundException::new);
        return buildBio(user);
    }

    @Transactional
    public BioResponse updateBio(Long id, BioRequest request) {
        AppUser user = users.findById(id).orElseThrow(NotFoundException::new);
        if (!"adopter".equals(user.getRole())) {
            throw new UnsupportedOperationException("Dog bio comes in the next step");
        }
        saveAdopterBio(user, request);
        return buildBio(user);
    }

    private BioResponse buildBio(AppUser user) {
        if (!"adopter".equals(user.getRole())) {
            throw new UnsupportedOperationException("Dog bio comes in the next step");
        }
        return adopterBio(user);
    }

    private AdopterBioResponse adopterBio(AppUser user) {
        Long id = user.getId();
        AdopterProfile profile = adopterProfiles.findByAppUserId(id).orElseGet(AdopterProfile::new);
        AdopterPreference pref = adopterPreferences.findByAppUserId(id).orElseGet(AdopterPreference::new);
        List<String> countries = adopterCountries.findByAppUserIdOrderById(id).stream()
                .map(AdopterCountry::getCountry)
                .toList();

        Preferences preferences = new Preferences(
                list(pref.getWantedSize()),
                list(pref.getWantedAgeGroup()),
                list(pref.getWantedEnergyLevel()),
                pref.getWantedGoodWithCats(),
                pref.getWantedGoodWithKids());

        return new AdopterBioResponse(id, user.getRole(),
                profile.getLivingSpace(), profile.getHasYard(), profile.getActivityLevel(),
                profile.getTimeAlone(), profile.getChildrenAtHome(), profile.getOtherPets(),
                profile.getExperienceLevel(), preferences, countries);
    }

    private void saveAdopterBio(AppUser user, BioRequest r) {
        Long id = user.getId();
        Map<String, String> errors = new LinkedHashMap<>();

        checkOne(errors, "livingSpace", r.livingSpace(), LIVING_SPACE);
        if (r.hasYard() == null) {
            errors.put("hasYard", "Required");
        }
        checkOne(errors, "activityLevel", r.activityLevel(), ACTIVITY_LEVEL);
        checkOne(errors, "timeAlone", r.timeAlone(), TIME_ALONE);
        checkOne(errors, "childrenAtHome", r.childrenAtHome(), CHILDREN_AT_HOME);
        checkOne(errors, "otherPets", r.otherPets(), OTHER_PETS);
        checkOne(errors, "experienceLevel", r.experienceLevel(), EXPERIENCE_LEVEL);

        Preferences pr = r.preferences();
        if (pr == null) {
            errors.put("preferences", "Required");
        } else {
            checkList(errors, "preferences.wantedSizes", pr.wantedSizes(), SIZE);
            checkList(errors, "preferences.wantedAgeGroups", pr.wantedAgeGroups(), AGE_GROUP);
            checkList(errors, "preferences.wantedEnergyLevels", pr.wantedEnergyLevels(), ENERGY_LEVEL);
            if (pr.wantedGoodWithCats() == null) {
                errors.put("preferences.wantedGoodWithCats", "Required");
            }
            if (pr.wantedGoodWithKids() == null) {
                errors.put("preferences.wantedGoodWithKids", "Required");
            }
        }
        checkList(errors, "adoptionCountries", r.adoptionCountries(), COUNTRY);

        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }

        AdopterProfile profile = adopterProfiles.findByAppUserId(id).orElseGet(() -> {
            AdopterProfile p = new AdopterProfile();
            p.setAppUserId(id);
            return p;
        });
        profile.setLivingSpace(r.livingSpace());
        profile.setHasYard(r.hasYard());
        profile.setActivityLevel(r.activityLevel());
        profile.setTimeAlone(r.timeAlone());
        profile.setChildrenAtHome(r.childrenAtHome());
        profile.setOtherPets(r.otherPets());
        profile.setExperienceLevel(r.experienceLevel());
        adopterProfiles.save(profile);

        AdopterPreference pref = adopterPreferences.findByAppUserId(id).orElseGet(() -> {
            AdopterPreference p = new AdopterPreference();
            p.setAppUserId(id);
            return p;
        });
        pref.setWantedSize(distinct(pr.wantedSizes()));
        pref.setWantedAgeGroup(distinct(pr.wantedAgeGroups()));
        pref.setWantedEnergyLevel(distinct(pr.wantedEnergyLevels()));
        pref.setWantedGoodWithCats(pr.wantedGoodWithCats());
        pref.setWantedGoodWithKids(pr.wantedGoodWithKids());
        adopterPreferences.save(pref);

        // Hibernate runs inserts before deletes, so flush the delete first
        adopterCountries.deleteByAppUserId(id);
        adopterCountries.flush();
        for (String country : distinct(r.adoptionCountries())) {
            AdopterCountry ac = new AdopterCountry();
            ac.setAppUserId(id);
            ac.setCountry(country);
            adopterCountries.save(ac);
        }
    }

    private static void checkOne(Map<String, String> errors, String field, String value, Set<String> allowed) {
        if (value == null || !allowed.contains(value)) {
            errors.put(field, "Must be one of: " + String.join(", ", allowed));
        }
    }

    private static void checkList(Map<String, String> errors, String field, List<String> values,
                                  Set<String> allowed) {
        if (values == null || values.isEmpty()) {
            errors.put(field, "Select at least one");
        } else if (!allowed.containsAll(values)) {
            errors.put(field, "Allowed values: " + String.join(", ", allowed));
        }
    }

    private static String[] distinct(List<String> values) {
        return values.stream().distinct().toArray(String[]::new);
    }

    private static List<String> list(String[] array) {
        return array == null ? List.of() : List.of(array);
    }

    private static <E> Set<String> values(E[] constants, Function<E, String> getter, String... exclude) {
        Set<String> excluded = Set.of(exclude);
        return Arrays.stream(constants)
                .map(getter)
                .filter(v -> !excluded.contains(v))
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }
}
