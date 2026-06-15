package com.example.universitychatbot.domain;

public record Grade(
        String courseCode,
        String courseName,
        Double score
) {
}
