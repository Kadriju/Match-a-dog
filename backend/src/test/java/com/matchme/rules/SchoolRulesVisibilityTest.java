package com.matchme.rules;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class SchoolRulesVisibilityTest {

    @Test
    void anOwnProfileIsVisible() {
        assertTrue(SchoolRules.canSeeProfile(true, false, false));
    }

    @Test
    void aRecommendedProfileIsVisible() {
        assertTrue(SchoolRules.canSeeProfile(false, true, false));
    }

    @Test
    void aConnectedOrRequestedProfileIsVisible() {
        assertTrue(SchoolRules.canSeeProfile(false, false, true));
    }

    @Test
    void everythingElseIsHidden() {
        assertFalse(SchoolRules.canSeeProfile(false, false, false));
    }
}