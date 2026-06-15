package com.example.universitychatbot.session;

import com.example.universitychatbot.domain.StudentContextSession;

public interface SessionStore {

    void save(StudentContextSession session);

    StudentContextSession findById(String sessionId);
}
