package com.matchme.seed;

import com.matchme.enums.ActivityLevel;
import com.matchme.enums.AdoptionStatus;
import com.matchme.enums.AgeGroup;
import com.matchme.enums.ChildrenAtHome;
import com.matchme.enums.Country;
import com.matchme.enums.EnergyLevel;
import com.matchme.enums.ExperienceLevel;
import com.matchme.enums.LivingSpace;
import com.matchme.enums.OtherPets;
import com.matchme.enums.Sex;
import com.matchme.enums.Size;
import com.matchme.enums.Temperament;
import com.matchme.enums.TimeAlone;
import com.matchme.enums.TrueFalseUnknown;
import com.matchme.enums.YesNoUnknown;
import java.util.ArrayList;
import java.util.List;

public final class SeedRecipe {

    // Countries the seeded users live in; the first ones are used most.
    private static final List<Country> COUNTRIES = List.of(
            Country.ESTONIA, Country.ESTONIA, Country.ESTONIA, Country.LATVIA,
            Country.LATVIA, Country.LITHUANIA, Country.FINLAND, Country.SWEDEN);

    private static final String[] ADOPTER_NAMES = {
            "Mari", "Liis", "Taaniel", "Kadri", "Jaan", "Eva", "Tiit", "Anna", "Peeter", "Helen",
            "Mart", "Laura", "Andres", "Kristiina", "Siim", "Maria", "Oskar", "Piret", "Karl", "Triin"};

    private static final String[] DOG_NAMES = {
            "Cookie", "Rocky", "Bruno", "Luna", "Max", "Bella", "Charlie", "Daisy", "Buddy", "Molly",
            "Rex", "Lucy", "Duke", "Sadie", "Bear", "Zoe", "Milo", "Ruby", "Jack", "Nala"};

    private static final String[] BREEDS = {
            "Mixed", "Labrador", "Husky", "Beagle", "Poodle", "Border Collie", "Terrier", "Spaniel"};

    public record AdopterSeed(
            String email, String name, Country country, String city, String aboutMe,
            LivingSpace livingSpace, boolean hasYard, ActivityLevel activityLevel,
            TimeAlone timeAlone, ChildrenAtHome childrenAtHome, OtherPets otherPets,
            ExperienceLevel experienceLevel,
            List<Size> wantedSizes, List<AgeGroup> wantedAgeGroups,
            List<EnergyLevel> wantedEnergyLevels,
            boolean wantedGoodWithCats, boolean wantedGoodWithKids,
            List<Country> adoptionCountries) {
    }

    public record DogSeed(
            String email, String name, Country country, String city, String aboutMe,
            Size size, int age, Sex sex, String breed, EnergyLevel energyLevel,
            Temperament temperament, YesNoUnknown goodWithKids, YesNoUnknown goodWithCats,
            YesNoUnknown goodWithDogs, AdoptionStatus adoptionStatus,
            TrueFalseUnknown needsYard, TrueFalseUnknown needsExperiencedOwner,
            TimeAlone maxTimeAlone, YesNoUnknown noSmallKids, YesNoUnknown onlyPet) {
    }

    private SeedRecipe() {
    }

    // Email of the n-th seeded adopter (n starts at 1). Seeded e-mails all end with @seed.example.
    public static String adopterEmail(int n) {
        return "adopter" + n + "@seed.example";
    }

    public static String dogEmail(int n) {
        return "dog" + n + "@seed.example";
    }

    public static List<AdopterSeed> adopters(int count) {
        List<AdopterSeed> list = new ArrayList<>();
        for (int n = 1; n <= count; n++) {
            list.add(adopter(n));
        }
        return list;
    }

    public static List<DogSeed> dogs(int count) {
        List<DogSeed> list = new ArrayList<>();
        for (int n = 1; n <= count; n++) {
            list.add(dog(n));
        }
        return list;
    }

    private static <T> T pick(T[] values, int n, int step) {
        return values[Math.floorMod(n * step, values.length)];
    }

    private static <T> T pick(List<T> values, int n, int step) {
        return values.get(Math.floorMod(n * step, values.size()));
    }

    static AdopterSeed adopter(int n) {
        Country country = pick(COUNTRIES, n, 1);
        LivingSpace livingSpace = pick(LivingSpace.values(), n, 3);
        // a yard is only likely in a house
        boolean hasYard = livingSpace == LivingSpace.HOUSE && n % 4 != 0;
        ActivityLevel activity = pick(ActivityLevel.values(), n, 1);
        TimeAlone timeAlone = pick(new TimeAlone[] {TimeAlone.SHORT, TimeAlone.MEDIUM, TimeAlone.LONG}, n, 7);
        ChildrenAtHome children = pick(ChildrenAtHome.values(), n, 5);
        OtherPets pets = pick(OtherPets.values(), n, 3);
        ExperienceLevel experience = pick(ExperienceLevel.values(), n, 2);

        // wishes: one to three sizes, ages and energy levels, in different combinations
        List<Size> sizes = new ArrayList<>(List.of(pick(Size.values(), n, 1)));
        if (n % 3 == 0) {
            Size second = pick(Size.values(), n + 1, 1);
            if (!sizes.contains(second)) {
                sizes.add(second);
            }
        }
        List<AgeGroup> ages = new ArrayList<>(List.of(pick(AgeGroup.values(), n, 2)));
        if (n % 4 == 0) {
            AgeGroup second = pick(AgeGroup.values(), n + 1, 1);
            if (!ages.contains(second)) {
                ages.add(second);
            }
        }
        List<EnergyLevel> energies = new ArrayList<>(List.of(
                pick(new EnergyLevel[] {EnergyLevel.LOW, EnergyLevel.MEDIUM, EnergyLevel.HIGH}, n, 1)));
        if (n % 5 == 0 && !energies.contains(EnergyLevel.MEDIUM)) {
            energies.add(EnergyLevel.MEDIUM);
        }

        // most adopters look in their own country; some in several
        List<Country> area = new ArrayList<>(List.of(country));
        if (n % 3 == 0) {
            area.add(Country.LATVIA);
        }
        if (n % 5 == 0) {
            area.add(Country.FINLAND);
        }
        List<Country> uniqueArea = area.stream().distinct().toList();

        String name = pick(ADOPTER_NAMES, n, 1) + " " + n;
        return new AdopterSeed(
                adopterEmail(n), name, country, "City " + (n % 10 + 1),
                "I am a fictitious adopter number " + n + ", looking for a dog.",
                livingSpace, hasYard, activity, timeAlone, children, pets, experience,
                sizes, ages, energies, n % 4 == 0, n % 6 == 0, uniqueArea);
    }

    static DogSeed dog(int n) {
        Country country = pick(COUNTRIES, n, 1);
        Size size = pick(Size.values(), n, 1);
        int age = (n * 7) % 13; // 0 to 12
        // some values are unknown, so the matching shows how it treats them
        EnergyLevel energy = n % 11 == 0 ? EnergyLevel.UNKNOWN : pick(
                new EnergyLevel[] {EnergyLevel.LOW, EnergyLevel.MEDIUM, EnergyLevel.HIGH}, n, 1);
        Temperament temperament = n % 13 == 0 ? Temperament.UNKNOWN : pick(Temperament.values(), n, 1);
        YesNoUnknown goodWithKids = n % 9 == 0 ? YesNoUnknown.UNKNOWN : pick(
                new YesNoUnknown[] {YesNoUnknown.YES, YesNoUnknown.NO, YesNoUnknown.YES}, n, 1);
        YesNoUnknown goodWithCats = n % 7 == 0 ? YesNoUnknown.UNKNOWN : pick(
                new YesNoUnknown[] {YesNoUnknown.YES, YesNoUnknown.NO}, n, 1);
        YesNoUnknown goodWithDogs = pick(
                new YesNoUnknown[] {YesNoUnknown.YES, YesNoUnknown.YES, YesNoUnknown.NO}, n, 1);
        // a few dogs are already adopted, so they must never be recommended
        AdoptionStatus status = n % 10 == 0 ? AdoptionStatus.ADOPTED
                : n % 8 == 0 ? AdoptionStatus.PENDING : AdoptionStatus.AVAILABLE;

        TrueFalseUnknown needsYard = n % 12 == 0 ? TrueFalseUnknown.UNKNOWN : pick(
                new TrueFalseUnknown[] {TrueFalseUnknown.FALSE, TrueFalseUnknown.TRUE, TrueFalseUnknown.FALSE}, n, 1);
        TrueFalseUnknown needsExperienced = pick(
                new TrueFalseUnknown[] {TrueFalseUnknown.FALSE, TrueFalseUnknown.FALSE, TrueFalseUnknown.TRUE}, n, 1);
        TimeAlone maxAlone = n % 14 == 0 ? TimeAlone.UNKNOWN : pick(
                new TimeAlone[] {TimeAlone.SHORT, TimeAlone.MEDIUM, TimeAlone.LONG}, n, 1);
        YesNoUnknown noSmallKids = goodWithKids == YesNoUnknown.NO ? YesNoUnknown.YES : pick(
                new YesNoUnknown[] {YesNoUnknown.NO, YesNoUnknown.NO, YesNoUnknown.YES}, n, 1);
        YesNoUnknown onlyPet = pick(
                new YesNoUnknown[] {YesNoUnknown.NO, YesNoUnknown.NO, YesNoUnknown.NO, YesNoUnknown.YES}, n, 1);

        String name = pick(DOG_NAMES, n, 1) + " " + n;
        return new DogSeed(
                dogEmail(n), name, country, "City " + (n % 10 + 1),
                "I am a fictitious dog number " + n + ", looking for a home.",
                size, age, pick(Sex.values(), n, 1), pick(BREEDS, n, 3), energy, temperament,
                goodWithKids, goodWithCats, goodWithDogs, status,
                needsYard, needsExperienced, maxAlone, noSmallKids, onlyPet);
    }
}