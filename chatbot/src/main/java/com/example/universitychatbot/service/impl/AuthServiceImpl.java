package com.example.universitychatbot.service.impl;

import com.example.universitychatbot.client.UniversityClient;
import com.example.universitychatbot.domain.StudentContextSession;
import com.example.universitychatbot.dto.auth.LoginRequest;
import com.example.universitychatbot.dto.auth.LoginResponse;
import com.example.universitychatbot.service.AuthService;
import com.example.universitychatbot.session.SessionStore;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class AuthServiceImpl implements AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthServiceImpl.class);

    private final UniversityClient universityClient;
    private final SessionStore sessionStore;

    public AuthServiceImpl(UniversityClient universityClient, SessionStore sessionStore) {
        this.universityClient = universityClient;
        this.sessionStore = sessionStore;
    }

    @Override
    public Mono<LoginResponse> login(LoginRequest request) {
        log.info("event=student_login_started registration={}", request.registration());

        return universityClient.authenticate(request.registration(), request.password())
                .map(student -> {
                    String sessionId = UUID.randomUUID().toString();
                    StudentContextSession session = StudentContextSession.withStudent(sessionId, student);
                    sessionStore.save(session);

                    log.info("event=student_login_succeeded registration={} sessionId={}",
                            request.registration(), sessionId);
                    return new LoginResponse(sessionId);
                });
    }
}
