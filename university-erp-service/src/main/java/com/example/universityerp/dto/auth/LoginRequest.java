package com.example.universityerp.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record LoginRequest(
        @NotBlank(message = "registration is required")
        @Pattern(regexp = "\\d{7,20}", message = "registration must be numeric")
        String registration,
        @NotBlank(message = "password is required")
        String password
) {
}
