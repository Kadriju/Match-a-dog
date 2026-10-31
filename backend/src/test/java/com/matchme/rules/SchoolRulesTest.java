package com.matchme.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.stream.LongStream;
import org.junit.jupiter.api.Test;

class SchoolRulesTest {

    @Test
    void atMostTenIdsAreKeptInTheSameOrder() {
        List<Long> ids = LongStream.rangeClosed(1, 12).boxed().toList();
        assertEquals(ids.subList(0, 10), SchoolRules.limit(ids));
    }

    @Test
    void shortListsAreLeftAlone() {
        assertEquals(List.of(5L, 3L), SchoolRules.limit(List.of(5L, 3L)));
        assertEquals(List.of(), SchoolRules.limit(List.of()));
    }
}