package com.matchme.seed;

import com.matchme.entity.AdopterCountry;
import com.matchme.entity.AdopterPreference;
import com.matchme.entity.AdopterProfile;
import com.matchme.entity.AppUser;
import com.matchme.entity.DogIdealHome;
import com.matchme.entity.DogProfile;
import com.matchme.enums.Role;
import com.matchme.repository.AdopterCountryRepository;
import com.matchme.repository.AdopterPreferenceRepository;
import com.matchme.repository.AdopterProfileRepository;
import com.matchme.repository.AppUserRepository;
import com.matchme.repository.DogIdealHomeRepository;
import com.matchme.repository.DogProfileRepository;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Loads and removes the fictitious users. Only used by the seed commands, never at normal start-up.
@Service
public class SeedService {

    // One shared test password for every seeded user (also written in the README).
    public static final String PASSWORD = "Password123!";

    // All seeded e-mails end with this, so removing them never touches real accounts.
    public static final String EMAIL_SUFFIX = "@seed.example";

    private final AppUserRepository users;
    private final AdopterProfileRepository adopterProfiles;
    private final AdopterPreferenceRepository adopterPreferences;
    private final AdopterCountryRepository adopterCountries;
    private final DogProfileRepository dogProfiles;
    private final DogIdealHomeRepository dogIdealHomes;
    private final PasswordEncoder passwordEncoder;
    private final JdbcTemplate jdbc;

    public SeedService(AppUserRepository users, AdopterProfileRepository adopterProfiles,
                       AdopterPreferenceRepository adopterPreferences,
                       AdopterCountryRepository adopterCountries,
                       DogProfileRepository dogProfiles, DogIdealHomeRepository dogIdealHomes,
                       PasswordEncoder passwordEncoder, JdbcTemplate jdbc) {
        this.users = users;
        this.adopterProfiles = adopterProfiles;
        this.adopterPreferences = adopterPreferences;
        this.adopterCountries = adopterCountries;
        this.dogProfiles = dogProfiles;
        this.dogIdealHomes = dogIdealHomes;
        this.passwordEncoder = passwordEncoder;
        this.jdbc = jdbc;
    }

    // Are there seeded users already? Then seeding again would only make duplicate e-mails.
    public boolean alreadySeeded() {
        return users.existsByEmail(SeedRecipe.adopterEmail(1)) || users.existsByEmail(SeedRecipe.dogEmail(1));
    }

    // Loads `count` adopters and `count` dogs, each with a complete profile.
    @Transactional
    public void seed(int count) {
        // one hash for everyone: the same password gives a different hash each time, but one is enough
        String hash = passwordEncoder.encode(PASSWORD);

        for (SeedRecipe.AdopterSeed a : SeedRecipe.adopters(count)) {
            AppUser user = newUser(a.email(), a.name(), Role.ADOPTER, a.country().getValue(), a.city(), hash);
            Long id = users.save(user).getId();

            AdopterProfile profile = new AdopterProfile();
            profile.setAppUserId(id);
            profile.setAboutMe(a.aboutMe());
            profile.setLivingSpace(a.livingSpace().getValue());
            profile.setHasYard(a.hasYard());
            profile.setActivityLevel(a.activityLevel().getValue());
            profile.setTimeAlone(a.timeAlone().getValue());
            profile.setChildrenAtHome(a.childrenAtHome().getValue());
            profile.setOtherPets(a.otherPets().getValue());
            profile.setExperienceLevel(a.experienceLevel().getValue());
            adopterProfiles.save(profile);

            AdopterPreference preference = new AdopterPreference();
            preference.setAppUserId(id);
            preference.setWantedSize(a.wantedSizes().stream().map(s -> s.getValue()).toArray(String[]::new));
            preference.setWantedAgeGroup(a.wantedAgeGroups().stream().map(g -> g.getValue()).toArray(String[]::new));
            preference.setWantedEnergyLevel(a.wantedEnergyLevels().stream().map(e -> e.getValue()).toArray(String[]::new));
            preference.setWantedGoodWithCats(a.wantedGoodWithCats());
            preference.setWantedGoodWithKids(a.wantedGoodWithKids());
            adopterPreferences.save(preference);

            for (var country : a.adoptionCountries()) {
                AdopterCountry ac = new AdopterCountry();
                ac.setAppUserId(id);
                ac.setCountry(country.getValue());
                adopterCountries.save(ac);
            }
        }

        for (SeedRecipe.DogSeed d : SeedRecipe.dogs(count)) {
            AppUser user = newUser(d.email(), d.name(), Role.DOG, d.country().getValue(), d.city(), hash);
            Long id = users.save(user).getId();

            DogProfile profile = new DogProfile();
            profile.setAppUserId(id);
            profile.setAboutMe(d.aboutMe());
            profile.setSize(d.size().getValue());
            profile.setAge(d.age());
            profile.setSex(d.sex().getValue());
            profile.setBreed(d.breed());
            profile.setEnergyLevel(d.energyLevel().getValue());
            profile.setTemperament(d.temperament().getValue());
            profile.setGoodWithKids(d.goodWithKids().getValue());
            profile.setGoodWithCats(d.goodWithCats().getValue());
            profile.setGoodWithDogs(d.goodWithDogs().getValue());
            profile.setAdoptionStatus(d.adoptionStatus().getValue());
            dogProfiles.save(profile);

            DogIdealHome home = new DogIdealHome();
            home.setAppUserId(id);
            home.setNeedsYard(d.needsYard().getValue());
            home.setNeedsExperiencedOwner(d.needsExperiencedOwner().getValue());
            home.setMaxTimeAlone(d.maxTimeAlone().getValue());
            home.setNoSmallKids(d.noSmallKids().getValue());
            home.setOnlyPet(d.onlyPet().getValue());
            dogIdealHomes.save(home);
        }
    }

    @Transactional
    public int drop() {
        String ids = "select id from matching.app_user where email like '%" + EMAIL_SUFFIX + "'";
        jdbc.update("delete from matching.chat_message where sender_id in (" + ids + ") or receiver_id in (" + ids + ")");
        jdbc.update("delete from matching.connection where requester_id in (" + ids + ") or receiver_id in (" + ids + ")");
        jdbc.update("delete from matching.dismissal where app_user_id in (" + ids + ") or dismissed_user_id in (" + ids + ")");
        jdbc.update("delete from matching.adopter_country where app_user_id in (" + ids + ")");
        jdbc.update("delete from matching.adopter_preference where app_user_id in (" + ids + ")");
        jdbc.update("delete from matching.adopter_profile where app_user_id in (" + ids + ")");
        jdbc.update("delete from matching.dog_ideal_home where app_user_id in (" + ids + ")");
        jdbc.update("delete from matching.dog_profile where app_user_id in (" + ids + ")");
        return jdbc.update("delete from matching.app_user where id in (" + ids + ")");
    }

    private AppUser newUser(String email, String name, Role role, String country, String city, String hash) {
        AppUser user = new AppUser();
        user.setEmail(email);
        user.setPasswordHash(hash);
        user.setName(name);
        user.setRole(role.getValue());
        user.setCountry(country);
        user.setCity(city);
        return user;
    }
}