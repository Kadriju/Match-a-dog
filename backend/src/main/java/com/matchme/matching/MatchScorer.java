package com.matchme.matching;

import java.util.List;

public final class MatchScorer {

    // Matches scoring below this are never returned.
    public static final double THRESHOLD = 60.0;

    // Adopter -> dog weights
    static final double W_ENERGY_WANTED = 3;
    static final double W_SIZE = 2;
    static final double W_AGE = 2;
    static final double W_GOOD_WITH_CATS_WANTED = 1;
    static final double W_GOOD_WITH_KIDS_WANTED = 1;

    // Dog -> adopter weights
    static final double W_ACTIVITY_VS_ENERGY = 3;
    static final double W_TIME_ALONE = 3;
    static final double W_EXPERIENCE = 3;
    static final double W_HOUSEHOLD = 2;

    // A dog field that is "unknown" earns half the points
    static final double UNKNOWN_CREDIT = 0.5;

    private static final List<String> LEVELS = List.of("low", "medium", "high");
    private static final List<String> TIME_ALONE = List.of("short", "medium", "long");

    private MatchScorer() {
    }

    // Final score from 0 to 100.
    public static double score(AdopterInput adopter, DogInput dog) {
        return (adopterToDog(adopter, dog) + dogToAdopter(adopter, dog)) / 2;
    }

    public static boolean isGoodEnough(AdopterInput adopter, DogInput dog) {
        return score(adopter, dog) >= THRESHOLD;
    }

    // How well the dog fits what the adopter wants, 0 to 100.
    public static double adopterToDog(AdopterInput adopter, DogInput dog) {
        double points = 0;
        double max = 0;

        max += W_ENERGY_WANTED;
        if (adopter.wantedEnergyLevels().contains(dog.energyLevel())) {
            points += W_ENERGY_WANTED;
        } else if ("unknown".equals(dog.energyLevel())) {
            points += W_ENERGY_WANTED * UNKNOWN_CREDIT;
        }

        max += W_SIZE;
        if (adopter.wantedSizes().contains(dog.size())) {
            points += W_SIZE;
        }

        max += W_AGE;
        if (adopter.wantedAgeGroups().contains(HardFilters.ageGroup(dog.age()))) {
            points += W_AGE;
        }

        max += W_GOOD_WITH_CATS_WANTED;
        points += W_GOOD_WITH_CATS_WANTED * (adopter.wantedGoodWithCats() ? yesNo(dog.goodWithCats()) : 1);

        max += W_GOOD_WITH_KIDS_WANTED;
        points += W_GOOD_WITH_KIDS_WANTED * (adopter.wantedGoodWithKids() ? yesNo(dog.goodWithKids()) : 1);

        return 100 * points / max;
    }

    // How well the adopter fits the dog's ideal home, 0 to 100.
    public static double dogToAdopter(AdopterInput adopter, DogInput dog) {
        double points = 0;
        double max = 0;

        max += W_ACTIVITY_VS_ENERGY;
        points += W_ACTIVITY_VS_ENERGY * activityVsEnergy(adopter.activityLevel(), dog.energyLevel());

        max += W_TIME_ALONE;
        points += W_TIME_ALONE * timeAlone(adopter.timeAlone(), dog.maxTimeAlone());

        max += W_EXPERIENCE;
        points += W_EXPERIENCE * experience(adopter.experienceLevel(), dog.needsExperiencedOwner());

        max += W_HOUSEHOLD;
        points += W_HOUSEHOLD * household(adopter, dog);

        return 100 * points / max;
    }

    // ---- parts, each from 0 (bad) to 1 (perfect) ----

    // Same level = 1, one step apart = 0.5, two steps apart = 0.
    static double activityVsEnergy(String activity, String dogEnergy) {
        if ("unknown".equals(dogEnergy)) {
            return UNKNOWN_CREDIT;
        }
        int gap = Math.abs(LEVELS.indexOf(activity) - LEVELS.indexOf(dogEnergy));
        return 1 - 0.5 * gap;
    }

    // Away no longer than the dog can cope with = 1. One step over = 0.3, two steps = 0.
    static double timeAlone(String adopterAway, String dogMax) {
        if ("unknown".equals(dogMax)) {
            return UNKNOWN_CREDIT;
        }
        int over = TIME_ALONE.indexOf(adopterAway) - TIME_ALONE.indexOf(dogMax);
        if (over <= 0) {
            return 1;
        }
        return over == 1 ? 0.3 : 0;
    }

    // Only matters when the dog needs an experienced owner.
    static double experience(String adopterExperience, String dogNeedsExperienced) {
        if ("unknown".equals(dogNeedsExperienced)) {
            return UNKNOWN_CREDIT;
        }
        if (!"true".equals(dogNeedsExperienced)) {
            return 1;
        }
        return switch (adopterExperience) {
            case "experienced" -> 1;
            case "some" -> 0.6;
            default -> 0;
        };
    }

    // Average over what is at home: children, cats, dogs. Nothing at home = 1.
    static double household(AdopterInput adopter, DogInput dog) {
        double sum = 0;
        int count = 0;
        if (!"none".equals(adopter.childrenAtHome())) {
            sum += yesNo(dog.goodWithKids());
            count++;
        }
        if ("cats".equals(adopter.otherPets()) || "cats_and_dogs".equals(adopter.otherPets())) {
            sum += yesNo(dog.goodWithCats());
            count++;
        }
        if ("dogs".equals(adopter.otherPets()) || "cats_and_dogs".equals(adopter.otherPets())) {
            sum += yesNo(dog.goodWithDogs());
            count++;
        }
        return count == 0 ? 1 : sum / count;
    }

    private static double yesNo(String value) {
        if ("yes".equals(value)) {
            return 1;
        }
        return "unknown".equals(value) ? UNKNOWN_CREDIT : 0;
    }
}