package com.example.universitychatbot.dto.external.university;

public record UniversityLoginResponse(
        String accessToken,
        long expiresIn,
        String refreshToken
) {
}
