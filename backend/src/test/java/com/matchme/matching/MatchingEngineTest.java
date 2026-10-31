package com.matchme.matching;

import static com.matchme.matching.TestProfiles.bruno;
import static com.matchme.matching.TestProfiles.cookie;
import static com.matchme.matching.TestProfiles.liis;
import static com.matchme.matching.TestProfiles.mari;
import static com.matchme.matching.TestProfiles.rocky;
import static com.matchme.matching.TestProfiles.taaniel;
import com.matchme.rules.SchoolRules;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.matchme.matching.TestProfiles.AdopterBuilder;
import com.matchme.matching.TestProfiles.DogBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class MatchingEngineTest {

    private static List<Long> dogsFor(AdopterBuilder adopter, Set<Long> excluded, DogBuilder... dogs) {
        List<DogInput> list = new ArrayList<>();
        for (DogBuilder d : dogs) {
            list.add(d.build());
        }
        return MatchingEngine.recommendDogs(adopter.build(), list, excluded);
    }

    // case 1: obviously good pair is recommended

    @Test
    void goodMatchIsRecommended() {
        assertEquals(List.of(cookie().id), dogsFor(mari(), Set.of(), cookie()));
    }

    // case 2: obviously poor pair is not

    @Test
    void poorMatchIsNotRecommended() {
        assertTrue(dogsFor(liis(), Set.of(), rocky()).isEmpty());
    }

    // case 3: country

    @Test
    void dogOutsideTheCountriesIsNotRecommendedUntilTheCountryIsAdded() {
        DogBuilder latvian = cookie();
        latvian.country = "Latvia";
        assertTrue(dogsFor(mari(), Set.of(), latvian).isEmpty());

        AdopterBuilder adopter = mari();
        adopter.adoptionCountries = Set.of("Estonia", "Latvia");
        assertEquals(List.of(latvian.id), dogsFor(adopter, Set.of(), latvian));
    }

    // case 4: dismissed dog

    @Test
    void dismissedDogIsNotRecommendedAgain() {
        assertEquals(List.of(bruno().id), dogsFor(taaniel(), Set.of(), bruno()));

        Set<Long> dismissed = Set.of(bruno().id);
        assertTrue(dogsFor(taaniel(), dismissed, bruno()).isEmpty());

        // editing the profile changes nothing: the dismissal is by id
        AdopterBuilder edited = taaniel();
        edited.activityLevel = "medium";
        edited.wantedEnergyLevels = Set.of("high", "medium");
        assertTrue(dogsFor(edited, dismissed, bruno()).isEmpty());
    }

    // case 5: more than 10 good matches

    @Test
    void unknownValuesRankLowerAndTheSchoolLimitKeepsTenDogs() {
        DogBuilder[] dogs = new DogBuilder[12];
        for (int i = 0; i < 12; i++) {
            DogBuilder d = cookie();
            d.id = 101 + i;
            d.sex = i % 2 == 0 ? "male" : "female";
            d.age = 2 + (i % 4); // ages 2 to 5
            if (i >= 10) {
                d.maxTimeAlone = "unknown"; // D11 and D12
            }
            dogs[i] = d;
        }

        List<Long> result = dogsFor(mari(), Set.of(), dogs);

        // the engine returns every match above the threshold, best first
        assertEquals(12, result.size());
        assertEquals(List.of(111L, 112L), result.subList(10, 12));

        // the school rule keeps the first ten
        assertEquals(List.of(101L, 102L, 103L, 104L, 105L, 106L, 107L, 108L, 109L, 110L),
                SchoolRules.limit(result));
    }

    // case 6: adopted dog

    @Test
    void adoptedDogIsNotRecommended() {
        DogBuilder luna = cookie();
        luna.id = 13;
        luna.adoptionStatus = "adopted";
        assertTrue(dogsFor(mari(), Set.of(), luna).isEmpty());
    }

    //  ranking

    @Test
    void bestMatchComesFirst() {
        DogBuilder perfect = cookie();
        perfect.id = 20;
        DogBuilder okay = cookie();
        okay.id = 21;
        okay.size = "large";

        assertEquals(List.of(20L, 21L), dogsFor(mari(), Set.of(), okay, perfect));
    }

    @Test
    void equalScoresComeInIdOrder() {
        DogBuilder a = cookie();
        a.id = 31;
        DogBuilder b = cookie();
        b.id = 30;
        assertEquals(List.of(30L, 31L), dogsFor(mari(), Set.of(), a, b));
    }

    // both roles: a dog gets adopters

    @Test
    void aDogGetsAdoptersAndPoorOnesAreLeftOut() {
        List<Long> result = MatchingEngine.recommendAdopters(cookie().build(),
                List.of(mari().build(), liis().build()), Set.of());
        assertEquals(List.of(mari().id), result);
    }

    @Test
    void excludedAdopterIsNotRecommendedToTheDog() {
        List<Long> result = MatchingEngine.recommendAdopters(cookie().build(),
                List.of(mari().build()), Set.of(mari().id));
        assertTrue(result.isEmpty());
    }
}
