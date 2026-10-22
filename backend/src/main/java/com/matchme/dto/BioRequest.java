package com.matchme.dto;

import java.util.List;

public record BioRequest(
        // adopter
        String livingSpace,
        Boolean hasYard,
        String activityLevel,
        String timeAlone,
        String childrenAtHome,
        String otherPets,
        String experienceLevel,
        Preferences preferences,
        List<String> adoptionCountries,
        
        // dog
        String size,
        Integer age,
        String sex,
        String breed,
        String energyLevel,
        String temperament,
        String goodWithKids,
        String goodWithCats,
        String goodWithDogs,
        String adoptionStatus,
        IdealHome idealHome
) {
    public record IdealHome(
            String needsYard,
            String needsExperiencedOwner,
            String maxTimeAlone,
            String noSmallKids,
            String onlyPet
    ) {
    }
}