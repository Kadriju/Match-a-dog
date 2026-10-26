package com.matchme.matching;

public record DogInput(
        long id,
        boolean complete,
        String adoptionStatus,
        String country,
        String sex,
        String breed,
        String size,
        int age,
        String energyLevel,
        String temperament,
        String goodWithKids,
        String goodWithCats,
        String goodWithDogs,
        
        // ideal home
        String needsYard,
        String needsExperiencedOwner,
        String maxTimeAlone,
        String noSmallKids,
        String onlyPet
) {
}