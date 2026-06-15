package com.example.universitychatbot.session.memory;

import com.example.universitychatbot.domain.StudentContextSession;
import com.example.universitychatbot.exception.SessionNotFoundException;
import com.example.universitychatbot.session.SessionStore;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

@Component
public class InMemorySessionStore implements SessionStore {

    // The interface allows future replacement by Redis or another distributed store.
    private final Map<String, StudentContextSession> sessions = new ConcurrentHashMap<>();

    @Override
    public void save(StudentContextSession session) {
        sessions.put(session.sessionId(), session);
    }

    @Override
    public StudentContextSession findById(String sessionId) {
        StudentContextSession session = sessions.get(sessionId);
        if (session == null) {
            throw new SessionNotFoundException("Session %s was not found or expired".formatted(sessionId));
        }
        return session;
    }
}
