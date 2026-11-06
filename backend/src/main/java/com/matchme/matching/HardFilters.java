package com.matchme.matching;

public final class HardFilters {

    private HardFilters() {
    }

    // Age group of a dog, worked out from its age in whole years (never stored).
    public static String ageGroup(int age) {
        if (age <= 1) {
            return "0_1";
        }
        if (age <= 5) {
            return "2_5";
        }
        return "6_plus";
    }

    // true when the dog passes every hard filter for this adopter.
    public static boolean passes(AdopterInput adopter, DogInput dog) {
        // incomplete profiles (either side)
        if (!adopter.complete() || !dog.complete()) {
            return false;
        }
        // adopted dogs are never recommended
        if (is(dog.adoptionStatus(), "adopted")) {
            return false;
        }
        // dog outside the adopter's adoption area
        if (adopter.adoptionCountries() == null
                || dog.country() == null
                || !adopter.adoptionCountries().contains(dog.country())) {
            return false;
        }
        // the dog's absolute needs
        if (is(dog.needsYard(), "true") && !adopter.hasYard()) {
            return false;
        }
        if (is(dog.noSmallKids(), "yes") && is(adopter.childrenAtHome(), "young_children")) {
            return false;
        }
        if (is(dog.onlyPet(), "yes") && !is(adopter.otherPets(), "none")) {
            return false;
        }
        if (is(dog.needsExperiencedOwner(), "true") && is(adopter.experienceLevel(), "first_dog")) {
            return false;
        }
        // two steps apart on a factor that decides whether an adoption works
        if (is(adopter.timeAlone(), "long") && is(dog.maxTimeAlone(), "short")) {
            return false;
        }
        if (is(adopter.activityLevel(), "low") && is(dog.energyLevel(), "high")) {
            return false;
        }
        if (is(adopter.activityLevel(), "high") && is(dog.energyLevel(), "low")
                && (adopter.wantedEnergyLevels() == null
                    || !adopter.wantedEnergyLevels().contains("low"))) {
            return false;
        }
        return true;
    }

    private static boolean is(String value, String expected) {
        return expected.equals(value);
    }
}
