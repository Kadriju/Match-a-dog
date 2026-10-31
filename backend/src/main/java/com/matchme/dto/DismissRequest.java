package com.matchme.dto;

import jakarta.validation.constraints.NotNull;

public record DismissRequest(@NotNull(message = "Required") Long userId) {
}
