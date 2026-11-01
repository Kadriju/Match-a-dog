package com.matchme.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SendMessageRequest(
        @NotBlank(message = "Required")
        @Size(max = 1000, message = "At most 1000 characters")
        String text) {
}