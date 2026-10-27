package com.matchme.matching;

import java.util.Set;

public record AdopterInput(
        long id,
        boolean complete,
        Set<String> adoptionCountries,
        String livingSpace,
        boolean hasYard,
        String activityLevel,
        String timeAlone,
        String experienceLevel,
        String childrenAtHome,
        String otherPets,
        Set<String> wantedSizes,
        Set<String> wantedAgeGroups,
        Set<String> wantedEnergyLevels,
        boolean wantedGoodWithCats,
        boolean wantedGoodWithKids
) {
}
