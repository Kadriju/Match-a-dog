package com.matchme.dto;

public record DogBioResponse(
        Long id,
        String role,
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
) implements BioResponse {

    public record IdealHome(
            String needsYard,
            String needsExperiencedOwner,
            String maxTimeAlone,
            String noSmallKids,
            String onlyPet
    ) {
    }
}
