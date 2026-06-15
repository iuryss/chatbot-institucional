package com.example.universitychatbot.domain;

import java.time.Instant;

public record ChatMessage(
        ChatSender sender,
        String content,
        Instant timestamp
) {
}
