package com.matchme.matching;

import static com.matchme.matching.TestProfiles.cookie;
import static com.matchme.matching.TestProfiles.liis;
import static com.matchme.matching.TestProfiles.mari;
import static com.matchme.matching.TestProfiles.rocky;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.matchme.matching.TestProfiles.AdopterBuilder;
import com.matchme.matching.TestProfiles.DogBuilder;
import java.util.Set;
import org.junit.jupiter.api.Test;

class HardFiltersTest {

    private static boolean passes(AdopterBuilder adopter, DogBuilder dog) {
        return HardFilters.passes(adopter.build(), dog.build());
    }

    // age group

    @Test
    void ageGroupIsWorkedOutFromWholeYears() {
        assertEquals("0_1", HardFilters.ageGroup(0));
        assertEquals("0_1", HardFilters.ageGroup(1));
        assertEquals("2_5", HardFilters.ageGroup(2));
        assertEquals("2_5", HardFilters.ageGroup(5));
        assertEquals("6_plus", HardFilters.ageGroup(6));
        assertEquals("6_plus", HardFilters.ageGroup(14));
    }

    // case 1: good pair passes

    @Test
    void goodPairPasses() {
        assertTrue(passes(mari(), cookie()));
    }

    // case 2: poor pair is stopped by the hard filters

    @Test
    void liisAndRockyDoNotPass() {
        assertFalse(passes(liis(), rocky()));
    }

    // case 3: adoption area

    @Test
    void dogOutsideTheAdoptionAreaDoesNotPass() {
        DogBuilder dog = cookie();
        dog.country = "Latvia";
        assertFalse(passes(mari(), dog));
    }

    @Test
    void dogPassesWhenItsCountryIsAddedToTheAdoptionArea() {
        DogBuilder dog = cookie();
        dog.country = "Latvia";
        AdopterBuilder adopter = mari();
        adopter.adoptionCountries = Set.of("Estonia", "Latvia");
        assertTrue(passes(adopter, dog));
    }

    // case 6: adopted dog

    @Test
    void adoptedDogDoesNotPass() {
        DogBuilder dog = cookie();
        dog.adoptionStatus = "adopted";
        assertFalse(passes(mari(), dog));
    }

    @Test
    void pendingDogStillPasses() {
        DogBuilder dog = cookie();
        dog.adoptionStatus = "pending";
        assertTrue(passes(mari(), dog));
    }

    // incomplete profiles

    @Test
    void incompleteAdopterDoesNotPass() {
        AdopterBuilder adopter = mari();
        adopter.complete = false;
        assertFalse(passes(adopter, cookie()));
    }

    @Test
    void incompleteDogDoesNotPass() {
        DogBuilder dog = cookie();
        dog.complete = false;
        assertFalse(passes(mari(), dog));
    }

    // the dog's absolute needs: yard

    @Test
    void dogThatNeedsAYardDoesNotPassWithoutOne() {
        DogBuilder dog = cookie();
        dog.needsYard = "true";
        AdopterBuilder adopter = mari();
        adopter.hasYard = false;
        assertFalse(passes(adopter, dog));
    }

    @Test
    void dogThatNeedsAYardPassesWithOne() {
        DogBuilder dog = cookie();
        dog.needsYard = "true";
        assertTrue(passes(mari(), dog));
    }

    @Test
    void unknownYardNeedNeverRulesADogOut() {
        DogBuilder dog = cookie();
        dog.needsYard = "unknown";
        AdopterBuilder adopter = mari();
        adopter.hasYard = false;
        assertTrue(passes(adopter, dog));
    }

    // the dog's absolute needs: small children

    @Test
    void dogThatNeedsNoSmallKidsDoesNotPassWithYoungChildren() {
        DogBuilder dog = cookie();
        dog.noSmallKids = "yes";
        AdopterBuilder adopter = mari();
        adopter.childrenAtHome = "young_children";
        assertFalse(passes(adopter, dog));
    }

    @Test
    void dogThatNeedsNoSmallKidsPassesWithoutYoungChildren() {
        DogBuilder dog = cookie();
        dog.noSmallKids = "yes";
        AdopterBuilder olderOnly = mari();
        olderOnly.childrenAtHome = "older_only";
        assertTrue(passes(mari(), dog));
        assertTrue(passes(olderOnly, dog));
    }

    @Test
    void unknownSmallKidsNeedNeverRulesADogOut() {
        DogBuilder dog = cookie();
        dog.noSmallKids = "unknown";
        AdopterBuilder adopter = mari();
        adopter.childrenAtHome = "young_children";
        assertTrue(passes(adopter, dog));
    }

    // the dog's absolute needs: only pet
    @Test
    void onlyPetDogDoesNotPassWhenAdopterHasOtherPets() {
        DogBuilder dog = cookie();
        dog.onlyPet = "yes";
        AdopterBuilder adopter = mari();
        adopter.otherPets = "cats";
        assertFalse(passes(adopter, dog));
    }

    @Test
    void onlyPetDogPassesWhenAdopterHasNoOtherPets() {
        DogBuilder dog = cookie();
        dog.onlyPet = "yes";
        assertTrue(passes(mari(), dog));
    }

    @Test
    void unknownOnlyPetNeverRulesADogOut() {
        DogBuilder dog = cookie();
        dog.onlyPet = "unknown";
        AdopterBuilder adopter = mari();
        adopter.otherPets = "cats_and_dogs";
        assertTrue(passes(adopter, dog));
    }

    // the dog's absolute needs: experienced owner

    @Test
    void dogThatNeedsAnExperiencedOwnerDoesNotPassForAFirstDog() {
        DogBuilder dog = cookie();
        dog.needsExperiencedOwner = "true";
        AdopterBuilder adopter = mari();
        adopter.experienceLevel = "first_dog";
        assertFalse(passes(adopter, dog));
    }

    @Test
    void dogThatNeedsAnExperiencedOwnerPassesForExperiencedAdopters() {
        DogBuilder dog = cookie();
        dog.needsExperiencedOwner = "true";
        AdopterBuilder some = mari();
        some.experienceLevel = "some";
        AdopterBuilder experienced = mari();
        experienced.experienceLevel = "experienced";
        assertTrue(passes(some, dog));
        assertTrue(passes(experienced, dog));
    }

    @Test
    void unknownExperienceNeedNeverRulesADogOut() {
        DogBuilder dog = cookie();
        dog.needsExperiencedOwner = "unknown";
        AdopterBuilder adopter = mari();
        adopter.experienceLevel = "first_dog";
        assertTrue(passes(adopter, dog));
    }

    // two steps apart: alone-time

    @Test
    void adopterAwayLongDoesNotPassADogThatCanOnlyBeAloneShortly() {
        DogBuilder dog = cookie();
        dog.maxTimeAlone = "short";
        AdopterBuilder adopter = mari();
        adopter.timeAlone = "long";
        assertFalse(passes(adopter, dog));
    }

    @Test
    void oneStepOverOnAloneTimeStillPasses() {
        AdopterBuilder adopter = mari();
        adopter.timeAlone = "long";
        assertTrue(passes(adopter, cookie()));
    }

    @Test
    void unknownAloneTimeNeverRulesADogOut() {
        DogBuilder dog = cookie();
        dog.maxTimeAlone = "unknown";
        AdopterBuilder adopter = mari();
        adopter.timeAlone = "long";
        assertTrue(passes(adopter, dog));
    }

    // two steps apart: activity vs. energy

    @Test
    void lowActivityDoesNotPassAHighEnergyDog() {
        DogBuilder dog = cookie();
        dog.energyLevel = "high";
        AdopterBuilder adopter = mari();
        adopter.activityLevel = "low";
        assertFalse(passes(adopter, dog));
    }

    @Test
    void oneStepApartOnActivityAndEnergyStillPasses() {
        AdopterBuilder adopter = mari();
        adopter.activityLevel = "low";
        assertTrue(passes(adopter, cookie()));
    }

    @Test
    void unknownEnergyNeverRulesADogOut() {
        DogBuilder dog = cookie();
        dog.energyLevel = "unknown";
        AdopterBuilder adopter = mari();
        adopter.activityLevel = "low";
        assertTrue(passes(adopter, dog));
    }

     @Test
    void unknownEnergyNeverRulesADogOutForAnActiveAdopter() {
        DogBuilder dog = cookie();
        dog.energyLevel = "unknown";
        AdopterBuilder adopter = mari();
        adopter.activityLevel = "high";
        assertTrue(passes(adopter, dog));
    }

     @Test
    void highActivityDoesNotPassALowEnergyDog() {
        DogBuilder dog = cookie();
        dog.energyLevel = "low";
        AdopterBuilder adopter = mari();
        adopter.activityLevel = "high";
        assertFalse(passes(adopter, dog));
    }

    @Test
    void highActivityPassesALowEnergyDogWhenTheAdopterAskedForOne() {
        DogBuilder dog = cookie();
        dog.energyLevel = "low";
        AdopterBuilder adopter = mari();
        adopter.activityLevel = "high";
        adopter.wantedEnergyLevels = Set.of("medium", "low");
        assertTrue(passes(adopter, dog));
    }

    @Test
    void oneStepApartOnTheActiveSideStillPasses() {
        AdopterBuilder adopter = mari();
        adopter.activityLevel = "high";
        assertTrue(passes(adopter, cookie()));

        DogBuilder lowEnergy = cookie();
        lowEnergy.energyLevel = "low";
        AdopterBuilder medium = mari();
        assertTrue(passes(medium, lowEnergy));
    }
}
