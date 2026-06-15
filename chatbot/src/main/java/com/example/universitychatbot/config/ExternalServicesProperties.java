package com.example.universitychatbot.config;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app.external")
public record ExternalServicesProperties(
        ServiceProperties university,
        ServiceProperties ai
) {

    public record ServiceProperties(@NotBlank String baseUrl) {
    }
}
