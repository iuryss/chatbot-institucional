package com.example.universitychatbot.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record LoginRequest(
        @NotBlank(message = "registration is required")
        String registration,
        @NotBlank(message = "password is required")
        String password
) {
}
