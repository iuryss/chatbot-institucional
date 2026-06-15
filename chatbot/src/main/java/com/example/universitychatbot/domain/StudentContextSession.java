package com.example.universitychatbot.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class StudentContextSession {

    private final String sessionId;
    private final Student student;
    private final List<ChatMessage> history;

    private StudentContextSession(String sessionId, Student student, List<ChatMessage> history) {
        this.sessionId = sessionId;
        this.student = student;
        this.history = history;
    }

    public static StudentContextSession withStudent(String sessionId, Student student) {
        return new StudentContextSession(sessionId, student, new ArrayList<>());
    }

    public String sessionId() {
        return sessionId;
    }

    public Student student() {
        return student;
    }

    public List<ChatMessage> history() {
        return Collections.unmodifiableList(history);
    }

    public void addMessage(ChatMessage message) {
        history.add(message);
    }
}
