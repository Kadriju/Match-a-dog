package com.matchme.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
        @NotBlank String aboutMe,
        @NotBlank String country,
        @Size(max = 100) String city
) {
}