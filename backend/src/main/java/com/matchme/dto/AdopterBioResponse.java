package com.matchme.dto;

import java.util.List;

public record AdopterBioResponse(
        Long id,
        String role,
        String livingSpace,
        Boolean hasYard,
        String activityLevel,
        String timeAlone,
        String childrenAtHome,
        String otherPets,
        String experienceLevel,
        Preferences preferences,
        List<String> adoptionCountries
) implements BioResponse {
}