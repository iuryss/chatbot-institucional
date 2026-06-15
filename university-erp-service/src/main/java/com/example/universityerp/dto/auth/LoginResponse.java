package com.example.universityerp.dto.auth;

public record LoginResponse(
        String accessToken,
        long expiresIn,
        String refreshToken
) {
}
