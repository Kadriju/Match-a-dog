package com.matchme.dto;

public record MeResponse(Long id, String name, String pictureUrl, String email, String role,
                         boolean profileComplete) {
}