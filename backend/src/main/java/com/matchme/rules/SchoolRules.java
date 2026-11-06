package com.matchme.rules;

import java.util.List;

// Rules that exist only because of the school assignment.
public final class SchoolRules {

    // From the assignment: at most 10 recommendations at a time.
    public static final int MAX_RECOMMENDATIONS = 10;

    private SchoolRules() {
    }

    public static List<Long> limit(List<Long> ids) {
        return ids.size() <= MAX_RECOMMENDATIONS
                ? ids
                : List.copyOf(ids.subList(0, MAX_RECOMMENDATIONS));
    }

    public static boolean canSeeProfile(boolean ownProfile, boolean recommended,
                                        boolean connectedOrRequested) {
        return ownProfile || recommended || connectedOrRequested;
    }
}