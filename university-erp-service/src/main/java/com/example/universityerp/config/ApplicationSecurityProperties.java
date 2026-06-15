package com.example.universityerp.config;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app.security")
public record ApplicationSecurityProperties(
        @NotBlank String allowedOrigin,
        JwtProperties jwt,
        RefreshTokenProperties refreshToken,
        LockProperties lock
) {

    public record JwtProperties(
            @NotBlank String secret,
            @Min(60) long expirationSeconds,
            @NotBlank String issuer
    ) {
    }

    public record RefreshTokenProperties(
            @Min(300) long expirationSeconds
    ) {
    }

    public record LockProperties(
            @Min(3) int maxAttempts,
            @Min(1) long durationMinutes
    ) {
    }
}
