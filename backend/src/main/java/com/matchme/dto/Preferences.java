package com.matchme.dto;

import java.util.List;

public record Preferences(
        List<String> wantedSizes,
        List<String> wantedAgeGroups,
        List<String> wantedEnergyLevels,
        Boolean wantedGoodWithCats,
        Boolean wantedGoodWithKids
) {
}