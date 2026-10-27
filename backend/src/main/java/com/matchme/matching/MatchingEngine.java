package com.matchme.matching;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.function.Function;

public final class MatchingEngine {

    // From the assignment: at most 10 recommendations at a time.
    public static final int MAX_RESULTS = 10;

    private MatchingEngine() {
    }

    // The dogs recommended to an adopter.
    public static List<Long> recommendDogs(AdopterInput adopter, Collection<DogInput> dogs,
                                           Set<Long> excludedDogIds) {
        return recommend(dogs, DogInput::id, excludedDogIds,
                dog -> HardFilters.passes(adopter, dog),
                dog -> MatchScorer.score(adopter, dog));
    }

    // The adopters recommended to a dog.
    public static List<Long> recommendAdopters(DogInput dog, Collection<AdopterInput> adopters,
                                               Set<Long> excludedAdopterIds) {
        return recommend(adopters, AdopterInput::id, excludedAdopterIds,
                adopter -> HardFilters.passes(adopter, dog),
                adopter -> MatchScorer.score(adopter, dog));
    }

    private static <T> List<Long> recommend(Collection<T> candidates, Function<T, Long> idOf,
                                            Set<Long> excludedIds,
                                            java.util.function.Predicate<T> passesFilters,
                                            java.util.function.ToDoubleFunction<T> scoreOf) {
        record Scored(long id, double score) {
        }

        return candidates.stream()
                .filter(c -> !excludedIds.contains(idOf.apply(c)))
                .filter(passesFilters)
                .map(c -> new Scored(idOf.apply(c), scoreOf.applyAsDouble(c)))
                .filter(s -> s.score() >= MatchScorer.THRESHOLD)
                // best first; equal scores in id order, so the result is always the same
                .sorted(Comparator.comparingDouble(Scored::score).reversed()
                        .thenComparingLong(Scored::id))
                .limit(MAX_RESULTS)
                .map(Scored::id)
                .toList();
    }
}
