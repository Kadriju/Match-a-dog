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
import org.junit.jupiter.api.Test;

class MatchScorerTest {

    private static final double DELTA = 1e-9;

    private static double score(AdopterBuilder adopter, DogBuilder dog) {
        return MatchScorer.score(adopter.build(), dog.build());
    }

    // case 1: obviously good pair

    @Test
    void perfectPairScores100AndIsGoodEnough() {
        assertEquals(100.0, score(mari(), cookie()), DELTA);
        assertTrue(MatchScorer.isGoodEnough(mari().build(), cookie().build()));
    }

    // case 2: obviously poor pair

    @Test
    void poorPairScoresFarBelowTheThreshold() {
        double score = score(liis(), rocky());
        assertTrue(score < MatchScorer.THRESHOLD, "score was " + score);
        assertFalse(MatchScorer.isGoodEnough(liis().build(), rocky().build()));
    }

    // two-way: a problem on one side lowers the final score

    @Test
    void unwantedSizeLowersTheScoreButStaysAboveTheThreshold() {
        DogBuilder dog = cookie();
        dog.size = "large";
        double score = score(mari(), dog);
        assertTrue(score < 100.0);
        assertTrue(score >= MatchScorer.THRESHOLD);
    }

    @Test
    void problemOnTheDogsSideLowersTheScoreToo() {
        AdopterBuilder adopter = mari();
        adopter.timeAlone = "long";
        assertTrue(score(adopter, cookie()) < 100.0);
    }

    // weights: what decides an adoption weighs more than nice-to-haves

    @Test
    void energyMismatchHurtsMoreThanAMissedNiceToHave() {
        AdopterBuilder wantsKidFriendly = mari();
        wantsKidFriendly.wantedGoodWithKids = true;
        DogBuilder notGoodWithKids = cookie();
        notGoodWithKids.goodWithKids = "no";

        DogBuilder wrongEnergy = cookie();
        wrongEnergy.energyLevel = "high";

        assertTrue(score(wantsKidFriendly, notGoodWithKids) > score(mari(), wrongEnergy));
    }

    // unknown: never rules a dog out, but earns fewer points

    @Test
    void unknownFieldScoresLowerThanAKnownMatchButAboveZero() {
        DogBuilder dog = cookie();
        dog.maxTimeAlone = "unknown";
        double unknown = score(mari(), dog);
        assertTrue(unknown < score(mari(), cookie()));
        assertTrue(unknown > 0);
        assertTrue(MatchScorer.isGoodEnough(mari().build(), dog.build()));
    }

    @Test
    void unknownEnergyScoresBetweenAMatchAndAMismatch() {
        DogBuilder unknownEnergy = cookie();
        unknownEnergy.energyLevel = "unknown";
        DogBuilder highEnergy = cookie();
        highEnergy.energyLevel = "high";

        double known = score(mari(), cookie());
        double unknown = score(mari(), unknownEnergy);
        double mismatch = score(mari(), highEnergy);

        assertTrue(known > unknown);
        assertTrue(unknown > mismatch);
    }

    // the parts

    @Test
    void activityVsEnergy() {
        assertEquals(1.0, MatchScorer.activityVsEnergy("medium", "medium"), DELTA);
        assertEquals(0.5, MatchScorer.activityVsEnergy("low", "medium"), DELTA);
        assertEquals(0.0, MatchScorer.activityVsEnergy("low", "high"), DELTA);
        assertEquals(0.5, MatchScorer.activityVsEnergy("medium", "unknown"), DELTA);
    }

    @Test
    void timeAloneOnlyPunishesBeingAwayLongerThanTheDogCanCope() {
        assertEquals(1.0, MatchScorer.timeAlone("short", "medium"), DELTA);
        assertEquals(1.0, MatchScorer.timeAlone("medium", "medium"), DELTA);
        assertEquals(0.3, MatchScorer.timeAlone("long", "medium"), DELTA);
        assertEquals(0.0, MatchScorer.timeAlone("long", "short"), DELTA);
        assertEquals(0.5, MatchScorer.timeAlone("short", "unknown"), DELTA);
    }

    @Test
    void experienceOnlyMattersWhenTheDogNeedsAnExperiencedOwner() {
        assertEquals(1.0, MatchScorer.experience("experienced", "true"), DELTA);
        assertEquals(0.6, MatchScorer.experience("some", "true"), DELTA);
        assertEquals(0.0, MatchScorer.experience("first_dog", "true"), DELTA);
        assertEquals(1.0, MatchScorer.experience("first_dog", "false"), DELTA);
        assertEquals(0.5, MatchScorer.experience("first_dog", "unknown"), DELTA);
    }

    @Test
    void householdIsPerfectWhenNothingIsAtHome() {
        assertEquals(1.0, MatchScorer.household(mari().build(), cookie().build()), DELTA);
    }

    @Test
    void householdAveragesChildrenCatsAndDogs() {
        AdopterBuilder adopter = mari();
        adopter.childrenAtHome = "older_only";
        adopter.otherPets = "cats";
        DogBuilder dog = cookie();
        dog.goodWithKids = "yes";
        dog.goodWithCats = "no";
        
        assertEquals(0.5, MatchScorer.household(adopter.build(), dog.build()), DELTA);
    }
}
