package com.matchme.matching;

import java.util.Set;

/**
 * Test profiles from docs/matching-test-cases.md.
 * Each method gives a fresh builder, so a test can change one field and build.
 * Fields the test cases do not list (noSmallKids, onlyPet) are set so they change nothing.
 */
public final class TestProfiles {

    private TestProfiles() {
    }

    public static final class AdopterBuilder {
        public long id = 1;
        public boolean complete = true;
        public Set<String> adoptionCountries = Set.of("Estonia");
        public String livingSpace = "house";
        public boolean hasYard = true;
        public String activityLevel = "medium";
        public String timeAlone = "short";
        public String experienceLevel = "some";
        public String childrenAtHome = "none";
        public String otherPets = "none";
        public Set<String> wantedSizes = Set.of("medium");
        public Set<String> wantedAgeGroups = Set.of("2_5");
        public Set<String> wantedEnergyLevels = Set.of("medium");
        public boolean wantedGoodWithCats = false;
        public boolean wantedGoodWithKids = false;

        public AdopterInput build() {
            return new AdopterInput(id, complete, adoptionCountries, livingSpace, hasYard,
                    activityLevel, timeAlone, experienceLevel, childrenAtHome, otherPets,
                    wantedSizes, wantedAgeGroups, wantedEnergyLevels,
                    wantedGoodWithCats, wantedGoodWithKids);
        }
    }

    public static final class DogBuilder {
        public long id = 10;
        public boolean complete = true;
        public String adoptionStatus = "available";
        public String country = "Estonia";
        public String sex = "male";
        public String breed = "Mixed";
        public String size = "medium";
        public int age = 3;
        public String energyLevel = "medium";
        public String temperament = "friendly";
        public String goodWithKids = "yes";
        public String goodWithCats = "yes";
        public String goodWithDogs = "yes";
        public String needsYard = "false";
        public String needsExperiencedOwner = "false";
        public String maxTimeAlone = "medium";
        public String noSmallKids = "no";
        public String onlyPet = "no";

        public DogInput build() {
            return new DogInput(id, complete, adoptionStatus, country, sex, breed, size, age,
                    energyLevel, temperament, goodWithKids, goodWithCats, goodWithDogs,
                    needsYard, needsExperiencedOwner, maxTimeAlone, noSmallKids, onlyPet);
        }
    }

    /** Adopter Mari: the good adopter. */
    public static AdopterBuilder mari() {
        return new AdopterBuilder();
    }

    /** Dog Cookie: the perfect match for Mari. */
    public static DogBuilder cookie() {
        return new DogBuilder();
    }

    /** Adopter Liis: first dog, small flat, no yard, young children and a cat. */
    public static AdopterBuilder liis() {
        AdopterBuilder b = new AdopterBuilder();
        b.id = 2;
        b.livingSpace = "apartment";
        b.hasYard = false;
        b.activityLevel = "low";
        b.timeAlone = "long";
        b.experienceLevel = "first_dog";
        b.childrenAtHome = "young_children";
        b.otherPets = "cats";
        b.wantedSizes = Set.of("small");
        b.wantedAgeGroups = Set.of("6_plus");
        b.wantedEnergyLevels = Set.of("low");
        return b;
    }

    /** Dog Rocky: the poor match for Liis. */
    public static DogBuilder rocky() {
        DogBuilder b = new DogBuilder();
        b.id = 11;
        b.size = "large";
        b.age = 2;
        b.energyLevel = "high";
        b.temperament = "protective";
        b.goodWithKids = "no";
        b.goodWithCats = "no";
        b.goodWithDogs = "no";
        b.needsYard = "true";
        b.needsExperiencedOwner = "true";
        b.maxTimeAlone = "short";
        b.noSmallKids = "unknown";
        b.onlyPet = "unknown";
        return b;
    }
}
